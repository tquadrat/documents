import static java.lang.Boolean.getBoolean;
import static java.lang.Integer.signum;
import static java.util.FormattableFlags.ALTERNATE;
import static java.util.FormattableFlags.LEFT_JUSTIFY;
import static java.util.regex.Pattern.compile;
import static org.apiguardian.api.API.Status.STABLE;

import java.io.Serial;
import java.io.Serializable;
import java.util.Formattable;
import java.util.Formatter;
import java.util.StringJoiner;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.IntStream;

/**
 *  <p>{@summary Instance of this class represents a German tax ID (the
 *  &quot;Steueridentifikationsnummer&quot; or &quot;Steuer-ID&quot; – do 
 *  not mix it up with the &quot;Steuernummer&quot;, that's something
 *  different).}</p>
 *  <p>The &quot;Steuer-ID&quot; consists of exactly 11 digits (e.g.,
 *  {@code 12345678911}) with no letters, special characters, or spaces –
 *  although it will be formatted like this
 *  <code>12&nbsp;345&nbsp;678&nbsp;911</code> even in official 
 *  documents.</p>
 *  <p>The first digit must never be 0, except for special test IDs.</p>
 *  <p>Usually test IDs are not permitted, but this can be configured 
 *  through the system property
 *  {@value #ALLOW_TEST_IDS},</p>
 *  <p>The 11<sup>th</sup> digit is a check digit, which is calculated 
 *  using a modulus method (&quot;ISO/IEC 7064 Mod 11, 10&quot;).</p>
 *  <p>Furthermore, exactly one digit must appear twice or three times 
 *  within the first ten digits; however, if a digit appears three times,
 *  these three occurrences must not be positioned consecutively.</p>
 */
public final class TaxIDGerman implements CharSequence, Comparable<TaxIDGerman>, Formattable, Serializable
{
        /*-----------*\
    ====** Constants **===================================================
        \*-----------*/
    /**
     *  <p>{@summary The name for the system property that controls 
     *  whether instances of this class for special test ids are allowed:
     *  {@value}.}</p>
     */
    public static final String ALLOW_TEST_IDS = "allowTestIDs";

    /**
     *  <p>{@summary The defined the length of a valid 
     *  &quot;Steuer-ID&quot;: {@value}.}</p>
     */
    public static final int LENGTH = 11;

    /**
     *  <p>{@summary The regular expression that is used to verify the
     *  basic structure of a tax id.} This is for the official format, the
     *  pattern is modified for test ids.</p>
     *  <p>Class
     *  {@link #getEffectivePattern()}
     *  to retrieve the pattern that is really used.</p>
     *
     *  @see #ALLOW_TEST_IDS
     */
    public static final String PATTERN_TaxID = "^[1-9][0-9]{10}$";

        /*------------*\
    ====** Attributes **==================================================
        \*------------*/
    /**
     *  <p>{@summary The value for the &quot;Steuer-ID&quot;.}</p>
     */
    private final String m_Value;

        /*------------------------*\
    ====** Static Initialisations **======================================
        \*------------------------*/
    /**
     *  <p>{@summary The flag that indicates whether instances of this 
     *  class for test ids are allowed.}</p>
     *
     *  @see #ALLOW_TEST_IDS
     */
    private static final boolean m_AllowTestIDs;

    /**
     *  <p>{@summary The pattern that is used to verify the format of a 
     *  tax id.}</p>
     */
    private static final Pattern m_TaxIDPattern;

    /**
     *  <p>{@summary The pattern that is used to detect three or more
     *  consecutive digits in the tax id.}</p>
     */
    private static final Pattern m_TripleDigitPattern;

    static
    {
        m_AllowTestIDs = getBoolean( ALLOW_TEST_IDS );
        final var taxIDPattern = m_AllowTestIDs ? "^[0-9]{11}$" : PATTERN_TaxID;

        final var tripleDigitPattern = "(\\d)\\1\\1";

        try
        {
            m_TaxIDPattern = compile( taxIDPattern );
            m_TripleDigitPattern = compile( tripleDigitPattern );
        }
        catch( final PatternSyntaxException e )
        {
            throw new ExceptionInInitializerError( e );
        }
    }

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  taxID   The tax id.
     *  @throws IllegalArgumentException    The format of the given tax id
     *      is not valid for a German
     *      &quot;Steueridentifikationsnummer&quot;.
     */
    public TaxIDGerman( final String taxID ) throws IllegalArgumentException
    {
        m_Value = validate( taxID );
    }   //  TaxIDGerman()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  <p>{@summary Calculate the check digit for the tax id.}</p>
     *  <p>The calculation rule is &quot;ISO/IEC 7064 Mod 11, 10&quot;</p>
     *
     *  @param  taxID   The first ten digits of a tax id.
     *  @return The check digit.
     */
    private static final int calculateCheckDigit( final CharSequence taxID )
    {
        var product = 10;
        for( var index = 0; index < taxID.length(); ++index )
        {
            final var digit = Character.digit( taxID.charAt( index ), 10 );
            var sum = (digit + product) % 10;
            if( sum == 0 ) sum = 10;
            product = (2 * sum) % 11;
        }

        final var retValue = (11 - product == 10) ? 0 : (11 - product);

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  calculateCheckDigit()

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
     *  <p>{@summary Checks whether the given sequence contains exactly
     *  one digit appearing two or three times.}</p>
     *
     *  @param  sequence    The first ten places of a tax id.
     *  @return {@true} if the condition is met, {@false} if not.
     */
    @SuppressWarnings( "Convert2streamapi" )
    private static final boolean checkFrequency( final CharSequence sequence )
    {
        var retValue = true;
        final var counts = new int[10];
        CountLoop:for( var i = 0; i < sequence.length(); ++i )
        {
            final var index = Character.digit( sequence.charAt( i ), 10 );
            if( ++counts[index] > 3 )
            {
                retValue = false;
                break CountLoop;
            }
        }   //  CountLoop:

        retValue = retValue && (1L == IntStream.of( counts ).filter( count -> count > 1 ).count());

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  checkDigitFrequency()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final IntStream codePoints() { return m_Value.codePoints(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int compareTo( final TaxIDGerman o )
    {
        final var retValue = signum( m_Value.compareTo( requireNonNullArgument( o, "o" ).m_Value ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  <p>{@summary Compares this object with the textual representation
     *  of a &quot;Steuer-ID&quot;.}</p>
     *
     *  @param  taxID   The &quot;Steuer-ID&quot; to compare with this
     *      one.
     *  @return A negative integer, zero, or a positive integer as the
     *      &quot;Steuer-ID&quot; represented by this object is less than,
     *      equal to, or greater than the specified tax id.
     *  @throws IllegalArgumentException    The provided tax id is not a
     *      valid &quot;Steuer-ID&quot;.
     *
     *  @see #compareTo(TaxIDGerman)
     */
    public final int compareTo( final String taxID ) throws IllegalArgumentException
    {
        final var retValue = compareTo( new TaxIDGerman( taxID ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean equals( final Object o )
    {
        var retValue = (this == o);
        if( !retValue && o instanceof final TaxIDGerman other )
        {
            retValue = m_Value.equals( other.m_Value );
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  equals()

    /**
     *  <p>{@summary Returns the formatted (&quot;pretty printed&quot;)
     *  &quot;Steuer-ID&quot;.}</p>
     *
     *  @return The &quot;Steuer-ID&quot;.
     */
    public final String formatted() { return formatted( " " ); }

    /**
     *  <p>{@summary Returns the formatted (&quot;pretty printed&quot;)
     *  &quot;Steuer-ID&quot;.}</p>
     *
     *  @param  separator   The separator.
     *  @return The &quot;Steuer-ID&quot;.
     */
    private final String formatted( final String separator )
    {
        final var buffer = new StringJoiner( separator );
        buffer.add( m_Value.substring( 0, 2 ) );
        buffer.add( m_Value.substring( 2, 5 ) );
        buffer.add( m_Value.substring( 5, 8 ) );
        buffer.add( m_Value.substring( 8 ) );
        final var retValue = buffer.toString();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  formatted()

    /**
     *  <p>{@inheritDoc}</p>
     *  <p>The method will format an &quot;Steuer-ID&quot; as
     *  &quot;{@code 12 345 678 911}&quot; when used with the
     *  format string &quot;{@code %s}&quot;</p>
     *  <p>With &quot;{@code %#s}&quot;, the groups are separated by
     *  &quot;{@code U+202F}&quot;(Narrow NBSP) instead of a blank:
     *  &quot;<code>12&#8239;345&#8239;678&#8239;911</code>&quot;</p>
     */
    @Override
    public final void formatTo( final Formatter formatter, final int flags, final int width, final int precision )
    {
        final var separator = (flags & ALTERNATE) != 0 ? "\u202F" : " ";
        formatter.format( pad( formatted( separator ), width, ' ', (flags & LEFT_JUSTIFY) != 0 ? PADDING_RIGHT : PADDING_LEFT, false ) );
    }   //  formatTo()

    /**
     *  <p>{@summary Returns the regular expression that is used to
     *  validate the base format of a tax id.}</p>
     *
     *  @return The pattern.
     */
    public static final String getEffectivePattern() { return m_TaxIDPattern.pattern(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int hashCode() { return m_Value.hashCode(); }

    /**
     *  <p>{@summary Checks whether the given tax id is a valid
     *  &quot;Steuer-ID&quot;.}</p>
     *
     *  @param  taxID   The tax id to check.
     *  @return {@true} if the given tax id is a valid
     *      &quot;Steuer-ID&quot;, otherwise {@false}.
     */
    public static final boolean isValid( final CharSequence taxID )
    {
        final var t = normalize( taxID );
        var retValue = m_TaxIDPattern.matcher( t ).matches();
        if( retValue )
        {
            final var firstTenDigits = t.subSequence( 0, LENGTH - 1 );
            retValue = !m_TripleDigitPattern.matcher( firstTenDigits ).find()
                && checkFrequency( firstTenDigits )
                && calculateCheckDigit( firstTenDigits ) == Character.digit( t.charAt( LENGTH - 1 ), 10 );
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  isValid()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int length() { return LENGTH; }

    /**
     *  <p>{@summary Normalises the given tax id by removing all blanks.}
     *  Other whitespace remains and renders the tax id invalid.</p>
     *
     *  @param  taxID   The tax id.
     *  @return The normalised taxID.
     */
    private static final String normalize( final CharSequence taxID )
    {
        final var retValue = requireNotBlankArgument( taxID, "taxID" )
            .toString()
            .strip()
            .replaceAll( "[\\s\u202F]+", EMPTY_STRING );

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
     *  {@summary Validates the given tax id.}
     *
     *  @param  taxID   The tax id to valid.
     *  @return The given tax id if it is a valid &quot;Steuer-ID&quot;.
     *  @throws IllegalArgumentException    The given tax id is not valid.
     */
    private final String validate( final String taxID ) throws IllegalArgumentException
    {
        final var retValue = normalize( taxID );
        final var length = retValue.length();
        if(  length != LENGTH )
        {
            throw new IllegalArgumentException( """
´´´´´´´´´´´´´´´´The given taxID "%s" is too %s: %d\
´´´´´´´´´´´´´´´´""".formatted( taxID, length > LENGTH ? "long" : "short", LENGTH ) );
        }
        if( !m_TaxIDPattern.matcher( retValue ).matches() )
        {
            throw new IllegalArgumentException( """
´´´´´´´´´´´´´´´´The given taxID contains invalid characters: %s\
´´´´´´´´´´´´´´´´""".formatted( taxID ) );
        }
        final var firstTenDigits = retValue.substring( 0, LENGTH - 1 );
        if( m_TripleDigitPattern.matcher( firstTenDigits ).find() )
        {
            throw new IllegalArgumentException( """
´´´´´´´´´´´´´´´´In the given taxID the same digit occurred three times consecutively: %s\
´´´´´´´´´´´´´´´´""".formatted( taxID ) );
        }
        if( !checkFrequency( firstTenDigits ) )
        {
            throw new IllegalArgumentException( """
´´´´´´´´´´´´´´´´In a taxID, exactly one digit must occur two or three times: %s\
´´´´´´´´´´´´´´´´""".formatted( taxID ) );
        }
        final var checkDigit = Character.digit( retValue.charAt( LENGTH - 1 ), 10 );
        final var expectedCheckDigit = calculateCheckDigit( firstTenDigits );
        if( expectedCheckDigit != checkDigit )
        {
            throw new IllegalArgumentException( """
´´´´´´´´´´´´´´´´Check digit '%2$d' does not match the expected value '%3$d': %1$s\
´´´´´´´´´´´´´´´´""".formatted( taxID, checkDigit, expectedCheckDigit ) );
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  validate()
}
//  class TaxIDGerman
