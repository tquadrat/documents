import static java.lang.Integer.signum;
import static java.lang.System.getProperty;
import static java.util.FormattableFlags.ALTERNATE;
import static java.util.FormattableFlags.LEFT_JUSTIFY;
import static java.util.Locale.IsoCountryCode.PART1_ALPHA2;
import static java.util.Locale.ROOT;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Formattable;
import java.util.Formatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.stream.IntStream;

/**
 *  <p>{@summary The representation for an &quot;IBAN&quot; (International
 *  Bank Account Number).}</p>
 *  <p>The validation algorithm is based on the specification in
 *  ISO&nbsp;13616 and ISO&nbsp;7064 MOD&nbsp;97-10./p>
 *  <p>Each IBAN starts with a country code (ISO 3166-1 alpha-2-Code) that
 *  identifies the country for the bank account. The length of the IBAN
 *  differs from country to country, the value can be obtained from a
 *  registry that is maintained at SWIFT. An excerpt of that registry as
 *  added to this library; for the release parameter refer to
 *  {@link #getReleaseNumber()}
 *  and
 *  {@link  #getReleaseDate()}.</p>
 *  <p>Through the system property
 *  {@value #IBAN_PARAMS_LOCATION}
 *  is it possible to provide an alternative registry. The file has the
 *  format of a Windows INI file with two groups:</p>
 *  <ul>
 *      <li>The group {@code [metadata]} with two entries, {@code release}
 *      for the release number and {@code date} for the release date.</li>
 *      <li>The group {@code [countries]}; the entries here use the
 *      country code as key, the value is the length of the IBAN.</li>
 *  </ul>
 *  <p>Not all countries support the IBAN.</p>
 *  <p>A valid IBAN does not guarantee that the respective bank account
 *  really exists.</p>
 *  <p>The static methods
 *  {@link #isValid(String)},
 *  {@link #isCountrySupported(String)},
 *  and
 *  {@link #isCountrySupported(Locale)}
 *  allow to validate an account number without the need to create an
 *  instance of this class first.</p>
 *  <p>The method
 *  {@link #toString()}
 *  returns the raw IBAN, without any formatting. To get a &quot;pretty
 *  printed&quot; output for the IBAN, use
 *  {@link #formatted()}
 *  or</p>
 *  {@snippet :
 *  "%s".formatted( iban );
 *  }
 *  <p>Both will return &quot;{@code DE43 1234 5678 9012 3456 78}&quot;
 *  for &quot;{@code DE43123456789012345678}&quot;</p>
 *  <p>With &quot;{@code %#s}&quot;, the groups are separated by
 *  &quot;{@code U+202F}&quot;(Narrow NBSP) instead of a blank.</p>
 */
public final class IBAN implements CharSequence, Comparable<IBAN>, Formattable, Serializable
{
        /*---------------*\
    ====** Inner Classes **===============================================
        \*---------------*/
    /**
     *  <p>{@summary The country specific parameters for an IBAN.}</p>
     *
     *  @param  locale  The country.
     *  @param  length  The IBAN length for that country.
     */
    private static record IBANParam( Locale locale, int length ) {}

    /**
     *  <p>{@summary The registry for IBAN related information.}</p>
     */
    private static final class IBANRegistry
    {
            /*-----------*\
        ====** Constants **===============================================
            \*-----------*/
        /**
         *  <p>{@summary The name of the group with the country
         *  information: {@value}.}</p>
         */
        public static final String GROUP_Countries = "countries";

        /**
         *  <p>{@summary The name of the group with the metadata
         *  information: {@value}.}</p>
         */
        public static final String GROUP_MetaData = "metadata";

        /**
         *  <p>{@summary The name for the field with the release date:
         *  {@value}.}</p>
         */
        public static final String KEY_ReleaseDate = "date";

        /**
         *  <p>{@summary The name for the field with the release number:
         *  {@value}.}</p>
         */
        public static final String KEY_ReleaseNumber = "release";

            /*------------*\
        ====** Attributes **==============================================
            \*------------*/
        /**
         *  <p>{@summary The data.}</p>
         */
        private final Map<Locale,IBANParam> m_Data;

        /**
         *  <p>{@summary The release date.}</p>
         */
        private final LocalDate m_ReleaseDate;

        /**
         *  <p>{@summary The release number.}</p>
         */
        private final int m_ReleaseNumber;

            /*--------------*\
        ====** Constructors **============================================
            \*--------------*/
        /**
         *  <p>{@summary {@constructor}}</p>
         *
         *  @param  releaseNumber   The release number for the data.
         *  @param  releaseDate The date the data was released.
         *  @param  data    The data.
         */
        private IBANRegistry( final int releaseNumber, final LocalDate releaseDate, final Map<Locale,IBANParam> data )
        {
            m_ReleaseNumber = releaseNumber;
            m_ReleaseDate = requireNonNullArgument( releaseDate, "releaseDate" );
            m_Data = Map.copyOf( requireNotEmptyArgument( data, "data" ) );
        }   //  IBANRegistry()

            /*---------*\
        ====** Methods **=================================================
            \*---------*/
        /**
         *  <p>{@summary Creates the registry.}</p>
         *
         *  @return The registry for the IBAN parameters.
         */
        public static final IBANRegistry create()
        {
            final ReadOnlyINIFile parameters;
            final var externalLocation = PathStringConverter.INSTANCE.fromString( getProperty( IBAN_PARAMS_LOCATION ) );
            if( nonNull( externalLocation ) )
            {
                try
                {
                    parameters = INIFile.open( externalLocation );
                }
                catch( final IOException e )
                {
                    throw new IllegalArgumentException( """
````````````````````````Cannot open IBAN parameters a location "%3$s".
````````````````````````System Property "%1$s" is set to : %2$s\
````````````````````````""".formatted( IBAN_PARAMS_LOCATION, getProperty( IBAN_PARAMS_LOCATION ), externalLocation.toAbsolutePath().normalize() ), e );
                }
            }
            else
            {
                final var inputStream = IBAN.class.getResourceAsStream( IBAN_PARAMS_NAME );
                if( isNull( inputStream ) )
                {
                    throw new IllegalArgumentException( """
````````````````````````Missing resource for the IBAN parameters: %s\
````````````````````````""".formatted( IBAN_PARAMS_NAME ) );
                }
                try( inputStream )
                {
                    parameters = ResourceINIFile.open( inputStream );
                }
                catch( final IOException e )
                {
                    throw new IllegalArgumentException( """
````````````````````````Failed to read IBAN parameters from resource "%s"\
````````````````````````""".formatted( IBAN_PARAMS_NAME ), e );
                }
            }

            final var releaseDate = parameters.getValue( GROUP_MetaData, KEY_ReleaseDate, LocalDateStringConverter.INSTANCE )
                .orElseGet( LocalDate::now );
            final var releaseNumber = parameters.getValue( GROUP_MetaData, KEY_ReleaseNumber, IntegerStringConverter.INSTANCE )
                .orElseThrow( () -> new IllegalArgumentException( "IBAN Parameters file has an invalid format" ) );
            final Map<Locale,IBANParam> countryParams = new HashMap<>();
            for( final var entry : parameters.listEntries( GROUP_Countries ) )
            {
                final var country = Locale.of( EMPTY_STRING, entry.key() );
                final var length = entry.value( IntegerStringConverter.INSTANCE );
                countryParams.put( country, new IBANParam( country, length ) );
            }

            final var retValue = new IBANRegistry( releaseNumber, releaseDate, countryParams );

            //---* Done *-------------------------------------------------
            return retValue;
        }   //  create()

        /**
         *  <p>{@summary Returns the IBAN parameters for the given
         *  country.}</p>
         *
         *  @param  country The country.
         *  @return An instance of
         *      {@link Optional}
         *      that holds the parameters.
         */
        public final Optional<IBANParam> getParams( final Locale country )
        {
            final var retValue = Optional.ofNullable( m_Data.get( requireNonNullArgument( country, "country" ) ) );

            //---* Done *-------------------------------------------------
            return retValue;
        }   //  getParams()

        /**
         *  <p>{@summary Returns the release date.}</p>
         *
         *  @return The release date.
         */
        public final LocalDate getReleaseDate() { return m_ReleaseDate; }

        /**
         *  <p>{@summary Returns the release number.}</p>
         *
         *  @return The release number.
         */
        public final String getReleaseNumber() { return Integer.toString( m_ReleaseNumber ); }
    }
    //  class IBANRegistry

    /**
     *  <p>{@summary The exception that is thrown if the format of the
     *  given account number is invalid.}</p>
     */
    public static final class InvalidIBANFormatException extends IllegalArgumentException
    {
            /*--------------*\
        ====** Constructors **============================================
            \*--------------*/
        /**
         *  <p>{@summary {@constructor}}</p>
         *
         *  @param  accountNumber   The invalid IBAN.
         *  @param  cause   The cause.
         */
        private InvalidIBANFormatException( final String accountNumber, final Throwable cause )
        {
            super( "The format of the given account number does not match the requirements for an IBAN: %s".formatted( accountNumber ), cause );
        }   //  InvalidIBANFormatException()

        /**
         *  <p>{@summary {@constructor}}</p>
         *
         *  @param  accountNumber   The invalid IBAN.
         */
        public InvalidIBANFormatException( final String accountNumber )
        {
            this( accountNumber, null );
        }   //  InvalidIBANFormatException()
    }
    //  class InvalidIBANFormatException

    /**
     *  <p>{@summary The exception that is thrown if the identified
     *  country does not support the official IBAN format for account
     *  numbers.}</p>
     */
    public static final class UnsupportedCountryException extends IllegalArgumentException
    {
            /*--------------*\
        ====** Constructors **============================================
            \*--------------*/
        /**
         *  <p>{@summary {@constructor}}</p>
         *
         *  @param  country The unsupported country
         *  @param  accountNumber   The invalid IBAN.
         */
        private UnsupportedCountryException( final Locale country, final String accountNumber )
        {
            super( """
````````````````The account number "%1$s" specifies a country that does not support the IBAN format: %2$s (%3$s)\
````````````````""".formatted( accountNumber, requireNonNullArgument( country, "country" ).getDisplayCountry( ROOT ), country.getCountry()) );
        }   //  UnsupportedCountryException()
    }
    //  class UnsupportedCountryException

        /*-----------*\
    ====** Constants **===================================================
        \*-----------*/
    /**
     *  <p>{@summary The name of the system property for the location of
     *  the IBAN parameters: {@value}.}</p>
     */
    public static final String IBAN_PARAMS_LOCATION = "org.tquadrat.foundation.value.IBANParams";

    /**
     *  The name of the resource file that holds the default IBAN
     *  parameters: {@value}.
     */
    public static final String IBAN_PARAMS_NAME = "IBANParams.ini";

        /*------------*\
    ====** Attributes **==================================================
        \*------------*/
    /**
     *  <p>{@summary The country for the account number.}</p>
     */
    private final Locale m_Country;

    /**
     *  <p>{@summary The value.}</p>
     */
    private final String m_Value;

        /*------------------------*\
    ====** Static Initialisations **======================================
        \*------------------------*/
    /**
     *  <p>{@summary The IBAN registry.}</p>
     */
    private static final Lazy<IBANRegistry> m_IBANRegistry = Lazy.use( IBANRegistry::create );

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *  <p>To be a valid IBAN, the account number may contain only digits
     *  0 to 9, and the (ASCII) letters in upper or lower case. All
     *  whitespace is eliminated before validation.</p>
     *
     *  @param  accountNumber   The account number.
     *  @throws IllegalArgumentException    The format of the given account
     *      number is invalid.
     */
    public IBAN( final String accountNumber )
    {
        final var candidate = normalize( accountNumber );
        m_Country = extractCountry( candidate ).orElseThrow( () -> new IllegalArgumentException( "Unknown Country Code: %s".formatted( candidate.substring( 0, 2 ) ) ) );
        m_Value = validate( m_Country, candidate );
    }   //  IBAN()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final char charAt( final int index ) throws IndexOutOfBoundsException
    {
        final var retValue = m_Value.charAt( index );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  charAt()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final IntStream chars() { return m_Value.chars(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final IntStream codePoints() { return m_Value.codePoints(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int compareTo( final IBAN o )
    {
        final var retValue = signum( m_Value.compareTo( requireNonNullArgument( o, "o" ).m_Value ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  <p>{@summary Compares this object with the textual representation
     *  of an IBAN.}</p>
     *
     *  @param  accountNumber   The account number to compare with this
     *      one.
     *  @return A negative integer, zero, or a positive integer as the
     *      IBAN represented by this object is less than, equal to, or
     *      greater than the specified account number.
     *  @throws IllegalArgumentException    The provided account number is
     *      not a valid IBAN.
     *
     *  @see #compareTo(IBAN)
     */
    public final int compareTo( final String accountNumber ) throws IllegalArgumentException
    {
        final var retValue = compareTo( new IBAN( accountNumber ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean equals( final Object o )
    {
        var retValue = this == o;
        if( !retValue && o instanceof final IBAN other )
        {
            retValue = m_Value.equals( other.m_Value );
        }
        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  equals()

    /**
     *  <p>{@summary Extracts the country code from the given account
     *  number.}</p>
     *
     *  @param  accountNumber   The account number.
     *  @return An instance of
     *      {@link Optional}
     *      that holds the identified country.
     */
    private static final Optional<Locale> extractCountry( final String accountNumber )
    {
        final var countryCode = accountNumber.substring( 0, 2 ).toUpperCase( ROOT );
        final var retValue = Optional.ofNullable( Locale.getISOCountries( PART1_ALPHA2 ).contains( countryCode )
            ? Locale.of( EMPTY_STRING, countryCode )
            : null );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  extractCountry()

    /**
     *  <p>{@summary Returns the formatted (&quot;pretty printed&quot;)
     *  IBAN.}</p>
     *
     *  @return The IBAN.
     */
    public final String formatted() { return formatted( " " ); }

    /**
     *  <p>{@summary Returns the formatted (&quot;pretty printed&quot;)
     *  IBAN.}</p>
     *
     *  @param  separator   The separator.
     *  @return The IBAN.
     */
    private final String formatted( final String separator )
    {
        final var buffer = new StringJoiner( separator );
        final var length = m_Value.length();
        var index = 0;
        //noinspection ForLoopWithMissingComponent
        for( ; index + 4 < length; index += 4 )
        {
            buffer.add( m_Value.substring( index, index + 4 ) );
        }
        if( index < length ) buffer.add( m_Value.substring( index ) );
        final var retValue = buffer.toString();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  formatted()

    /**
     *  <p>{@inheritDoc}</p>
     *  <p>The method will format an IBAN as
     *  &quot;{@code DE43 1234 5678 9012 3456 78}&quot; when used with the
     *  format string &quot;{@code %s}&quot;</p>
     *  <p>With &quot;{@code %#s}&quot;, the groups are separated by
     *  &quot;{@code U+202F}&quot;(Narrow NBSP) instead of a blank.</p>
     */
    @Override
    public final void formatTo( final Formatter formatter, final int flags, final int width, final int precision )
    {
        final var separator = (flags & ALTERNATE) != 0 ? "\u202F" : " ";
        formatter.format( pad( formatted( separator ), width, ' ', (flags & LEFT_JUSTIFY) != 0 ? PADDING_RIGHT : PADDING_LEFT, false ) );
    }   //  formatTo()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final void getChars( final int srcBegin, final int srcEnd, final char[] dst, final int dstBegin )
    {
        m_Value.getChars( srcBegin, srcEnd, requireNonNullArgument( dst, "dst" ), dstBegin );
    }   //  getChars()

    /**
     *  <p>{@summary Returns the country for the IBAN.}</p>
     *
     *  @return The country for the IBAN.
     */
    public final Locale getCountry() { return m_Country; }

    /**
     *  <p>{@summary Returns the release date for the IBAN parameters that
     *  are used for the validation.}</p>
     *
     *  @return The release date.
     */
    public static final LocalDate getReleaseDate() { return m_IBANRegistry.get().getReleaseDate(); }

    /**
     *  <p>{@summary Returns the release number for the IBAN parameters
     *  that are used for the validation.}</p>
     *
     *  @return The release number.
     */
    public static final String getReleaseNumber() { return m_IBANRegistry.get().getReleaseNumber(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int hashCode() { return m_Value.hashCode(); }

    /**
     *  <p>{@summary Checks whether the given country is supported for an
     *  IBAN.}</p>
     *
     *  @param  country The ISO 2-letter country code according to
     *      ISO3166-1.
     *  @return {@true} if the country is supported for an IBAN, {@false}
     *      if not, or if the code is not a valid country code.
     */
    public static final boolean isCountrySupported( final String country )
    {
        final var retValue = Locale.getISOCountries( PART1_ALPHA2 ).contains( requireNotBlankArgument( country, "country" ).toUpperCase( ROOT ) )
            && isCountrySupported( Locale.of( EMPTY_STRING, country ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  isCountrySupported()

    /**
     *  <p>{@summary Checks whether the given country is supported for an
     *  IBAN.}</p>
     *
     *  @param  country The country.
     *  @return {@true} if the country is supported for an IBAN, {@false}
     *      otherwise.
     */
    public static final boolean isCountrySupported( final Locale country )
    {
        @SuppressWarnings( "StandardVariableNames" )
        final var c = Locale.of( EMPTY_STRING, requireNonNullArgument( country, "country" ).getCountry() );
        final var retValue = m_IBANRegistry.get()
            .getParams( c )
            .isPresent();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  isCountrySupported()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean isEmpty() { return false; }

    /**
     *  <p>{@summary Checks whether the format of the given account
     *  numbers is valid for an IBAN.}</p>
     *
     *  @param  accountNumber   The account number.
     *  @return {@true} if the account number conforms a valid IBAN,
     *      {@false} otherwise.
     */
    public static final boolean isValid( final String accountNumber )
    {
        /*
         * null check is done by normalize().
         */
        final var candidate = normalize( accountNumber );
        final var countryCode = extractCountry( candidate );
        var retValue = countryCode.isPresent();
        if( retValue )
        {
            final var params = m_IBANRegistry.get().getParams( countryCode.get() );
            //noinspection AssignmentUsedAsCondition,NestedAssignment
            if( retValue = params.isPresent() )
            {
                retValue = isValid( candidate, params.get() );
            }
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  isValid()

    /**
     *  <p>{@summary Performs the validation of the given account
     *  number.}</p>
     *
     *  @param  accountNumber   The account number.
     *  @param  params  The IBAN parameters for the country of the account
     *      number.
     *  @return {@true} if the account number is a valid IBAN, {@false}
     *      otherwise.
     */
    private static final boolean isValid( final String accountNumber, final IBANParam params )
    {
        final var len = requireNotBlankArgument( accountNumber, "accountNumber" ).length();
        var retValue = (len == requireNonNullArgument( params, "params" ).length());

        if( retValue )
        {
            /*
             * Check the structure: two letters, followed by two digits, the
             * remainder digits or letters (only ASCII).
             */
            for( var i = 0; i < len && retValue; ++i )
            {
                final var c = accountNumber.charAt( i );
                retValue = switch( i )
                {
                    case 0, 1 -> isBetween( c, 'A', 'Z', true );
                    case 2, 3 -> isBetween( c, '0', '9', true );
                    default -> isBetween( c, '0', '9', true ) || isBetween( c, 'A', 'Z', true );
                };
            }
        }

        if( retValue )
        {
            final var divisor = 97;
            var remainder = 0;
            for( var i = 0; i < len; ++i )
            {
                final var c = accountNumber.charAt( (i + 4) % len ); // Move the first 4 to the end
                final var value = Character.digit( c, 36 ); // '0'-'9' -> 0-9, 'A'-'Z' -> 10-35
                remainder = value > 9
                    ? (remainder * 100 + value) % divisor
                    : (remainder * 10 + value) % divisor;
            }
            retValue = remainder == 1;
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  isValid()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int length() { return m_Value.length(); }

    /**
     *  <p>{@summary Normalises the given account number.}</p>
     *  <p>The means that whitespace will be eliminated and the letters
     *  will be changed to uppercase.</p>
     *
     *  @param  accountNumber   The raw account number.
     *  @return The normalised account number.
     */
    private static final String normalize( final String accountNumber )
    {
        final var retValue = requireNotBlankArgument( accountNumber, "accountNumber" )
            .strip()
            .replaceAll( "[\\s\\u200B\\u202F]+", EMPTY_STRING )
            .toUpperCase( ROOT );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  normalize()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final CharSequence subSequence( final int start, final int end ) throws IndexOutOfBoundsException
    {
        final var retValue = m_Value.subSequence( start, end );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  subSequence()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final String toString() { return m_Value; }

    /**
     *  <p>{@summary Validates whether the given account number is a valid
     *  IBAN.}</p>
     *
     *  @param  country The country for the account number.
     *  @param  accountNumber   The account number to verify.
     *  @return The account number if the validation is successful.
     *  @throws IllegalArgumentException    The validation failed.
     */
    private final String validate( final Locale country, final String accountNumber )
    {
        final var params = m_IBANRegistry.get()
            .getParams( country )
            .orElseThrow( () -> new UnsupportedCountryException( country, accountNumber ) );
        if( !isValid( accountNumber, params ) )
        {
            throw new InvalidIBANFormatException( accountNumber );
        }

        //---* Done *-----------------------------------------------------
        return accountNumber;
    }   //  validate()
}
//  class IBAN