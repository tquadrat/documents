import static java.text.Normalizer.Form.NFC;
import static java.util.Locale.ROOT;
import static java.util.regex.Pattern.compile;

import java.net.IDN;
import java.text.Normalizer;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.IntStream;

/**
 *  <p>{@summary The implementation of a semantic type for an email
 *  address.}</p>
 *  <p>Usually, you should use the class
 *  <code>{@href https://jakarta.ee/specifications/mail/2.1/apidocs/ jakarta.mail/jakarta/mail/internet/InternetAddress.html jakarta.mail.internet.InternetAddress}</code>
 *  to represent an email address, but this would require that you include
 *  the Jakarta Mail Library to your project.</p>
 *  <p>In addition, the validation provided by that class is a little bit
 *  weak, and it works only for the constructors of that class.</p>
 *
 *  @param  emailAddress    The email address;
 */
public final record EmailAddress( String emailAddress ) implements CharSequence
{
        /*-----------*\
    ====** Constants **===================================================
        \*-----------*/
    /**
     *  <p>{@summary The regular expression that is used to validate the
     *  email domain after is was converted to puny code through a call to
     *  {@link IDN#toASCII(String)},
     *  including the {@code xn--} TLDs: {@value}.}</p>
     */
    public static final String ASCII_DOMAIN_PATTERN = "^(?=.{1,253}$)(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)" + "+(?:[a-z]{2,63}|xn--[a-z0-9]{2,59})$";

    /**
     *  <p>{@summary The regular expression that is used to parse the
     *  local part of an email address: {@value}.}</p>
     */
    public static final String LOCAL_PATTERN = "^[\\p{L}\\p{N}!#$%&'*+/=?^_`{|}~-]" + "+(?:\\.[\\p{L}\\p{N}!#$%&'*+/=?^_`{|}~-]+)*$";

        /*------------------------*\
    ====** Static Initialisations **======================================
        \*------------------------*/
    /**
     *  <p>{@summary The pattern that is used to validate the email domain
     *  after is was converted to puny code through a call to
     *  {@link IDN#toASCII(String)},
     *  including the {@code xn--} TLDs.}</p>
     */
    private static final Pattern m_ASCIIDomainPattern;

    /**
     *  <p>{@summary Combines the local part with the email domain.}</p>
     */
    private static final BiFunction<String,String,String> m_Combiner;

    /**
     *  <p>{@summary The pattern that is used to parse the local part of
     *  an email address.}</p>
     */
    private static final Pattern m_LocalPattern;

    static
    {
        try
        {
            m_ASCIIDomainPattern = compile( ASCII_DOMAIN_PATTERN );
            m_LocalPattern = compile( LOCAL_PATTERN );
        }
        catch( final PatternSyntaxException e )
        {
            throw new ExceptionInInitializerError( e );
        }

        m_Combiner = (left,right) -> left.concat( "@" ).concat( right );
    }

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  emailAddress    The email address.
     */
    public EmailAddress
    {
        emailAddress = validate( emailAddress );
    }   //  EmailAddress()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  <p>{@summary Returns the domain part of the email address as ASCII
     *  puny code.} For example, &quot;bücher.de&quot; is returned as
     *  &quot;xn--bcher-kva.de&quot;.</p>
     *
     *  @return The email domain as puny code if necessary.
     */
    public final String asciiDomain()
    {
        final var retValue = IDN.toASCII( domain(), IDN.ALLOW_UNASSIGNED );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  asciiDomain()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final char charAt( final int index ) throws IndexOutOfBoundsException
    {
        final var retValue = emailAddress.charAt( index );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  charAt()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final IntStream chars() { return emailAddress.chars(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final IntStream codePoints() { return emailAddress.codePoints(); }

    /**
     *  <p>{@summary Returns the domain part of the email address.}</p>
     *
     *  @return The email domain.
     */
    public final String domain()
    {
        final var retValue = emailAddress.substring(emailAddress.indexOf( '@' ) + 1 );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  domain()

    /**
     *  <p>{@summary Validates the given email address.}</p>
     *
     *  @param  emailAddress    The email address to validate.
     *  @return {@true} if the email address is valid, {@false} if not.
     */
    @SuppressWarnings( "MagicNumber" )
    public static final boolean isValid( final String emailAddress )
    {
        /*
         * Null check is done by normalize() method.
         */
        final var normalized = normalize( emailAddress );
        final var partsOpt = splitEmailAddress( normalized );
        var retValue = partsOpt.isPresent();
        if( retValue )
        {
            final var parts = partsOpt.get();
            retValue = (parts.map( m_Combiner ).length() < 255) && validateLocalPart( parts.left() );
            if( retValue )
            {
                try
                {
                    final var asciiDomain = IDN.toASCII( parts.right(), IDN.ALLOW_UNASSIGNED );
                    retValue = m_ASCIIDomainPattern.matcher( asciiDomain ).matches();
                }
                catch( final IllegalArgumentException _ )
                {
                    retValue = false;
                }
            }
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  isValid()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int length() { return emailAddress.length(); }

    /**
     *  <p>{@summary Returns the local part of the email address.}</p>
     *
     *  @return The local part of the email address.
     */
    public final String localPart()
    {
        final var retValue = emailAddress.substring( 0, emailAddress.indexOf( '@' ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  localPart()

    /**
     *  <p>{@summary Performs Unicode normalisation on the given
     *  value.}</p>
     *
     *  @param  emailAddress    The value to normalise.
     *  @return The normalised value.
     */
    private static final String normalize( final String emailAddress )
    {
        final var retValue = Normalizer.normalize( requireNotBlankArgument( emailAddress, "value" ).trim(), NFC );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  normalize()

    /**
     *  <p>{@summary Splits the given email address into the local part
     *  ({@link Pair#left()})
     *  and the email domain
     *  ({@link Pair#right()}).}</p>
     *
     *  @param  emailAddress    The email address.
     *  @return An instance of
     *      {@link Optional}
     *      that holds the parts; if
     *      {@linkplain Optional#empty() empty}
     *      the email address is invalid.
     */
    private static final Optional<Pair<String,String>> splitEmailAddress( final String emailAddress )
    {
        final Optional<Pair<String,String>> retValue;
        final var atIndex = emailAddress.lastIndexOf( '@' );
        if( (atIndex <= 0) || (atIndex == emailAddress.length() - 1) )
        {
            retValue = Optional.empty();
        }
        else
        {
            final var local = emailAddress.substring( 0, atIndex );
            final var domain = emailAddress.substring( atIndex + 1 ).toLowerCase( ROOT );
            retValue = Optional.of( new Pair<>( local, domain ) );
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  splitEmailAddress()

    /**
     *  <p>{@summary Removes any plus-tag from the local part of an email
     *  address.} Useful for duplicate detection during registration.</p>
     *
     *  @return The email address without a plus-tag.
     */
    public final EmailAddress stripPlusTag()
    {
        final var local = localPart();
        final var plusIndex = local.indexOf( '+' );
        final var retValue = plusIndex <= 0
            ? this
            : new EmailAddress( local.substring( 0, plusIndex ).concat( "@" ).concat( domain() ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  stripPlusTag()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final CharSequence subSequence( final int start, final int end ) throws IndexOutOfBoundsException
    {
        final var retValue = emailAddress.subSequence( start, end );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  subSequence()

    /**
     *  <p>{@summary Returns this email address with its domain translated
     *  to puny code (if necessary).}</p>
     *
     *  @return The email address.
     */
    public final String toASCIIString() { return m_Combiner.apply( localPart(), asciiDomain() ); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final String toString() { return emailAddress; }

    /**
     *  <p>{@summary Validates the given email address.}</p>
     *
     *  @param  address The email address to validate.
     *  @return The valid and normalise email address.
     *  @throws IllegalArgumentException    The given email address is
     *      invalid.
     */
    @SuppressWarnings( "MagicNumber" )
    private static final String validate( final String address ) throws IllegalArgumentException
    {
        /*
         * Null check is done by normalize() method.
         */
        final var normalized = normalize( address );
        final var parts = splitEmailAddress( normalized ).orElseThrow( () -> new IllegalArgumentException( """
````````````Missing or misplaced "@" in email address: %s\
````````````""".formatted( address ) ) );
        if( parts.map( m_Combiner ).length() > 254 )
        {
            throw new IllegalArgumentException( """
````````````````The length (%2$d) of the email address exceeds 254 characters: %1$s\
````````````````""".formatted( address, parts.map( m_Combiner ).length() ) );
        }
        if( !validateLocalPart( parts.left() ) )
        {
            throw new IllegalArgumentException( """
````````````````Local part "%2$s" of the email address has invalid format: %1$s\
````````````````""".formatted( address, parts.left() ) );
        }
        final String asciiDomain;
        try
        {
            asciiDomain = IDN.toASCII( parts.right(), IDN.ALLOW_UNASSIGNED );
        }
        catch( final IllegalArgumentException e )
        {
            throw new IllegalArgumentException( """
````````````````IDN domain "%2$s" is invalid: %1$s\
````````````````""".formatted( address, parts.right() ), e );
        }
        if( !m_ASCIIDomainPattern.matcher( asciiDomain ).matches() )
        {
            throw new IllegalArgumentException( """
````````````````Email domain "%2$s" is invalid: %1$s\
````````````````""".formatted( address, parts.right() ) );
        }

        final var retValue = parts.map( m_Combiner );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  validate()

    /**
     *  <p>{@summary Validates the given local part of an email
     *  address.}</p>
     *
     *  @param  part    The local part of an email address to validate.
     *  @return {@true} if the given local part is valid, {@false}
     *      otherwise.
     */
    private static final boolean validateLocalPart( final String part )
    {
        final var retValue = (part.length() <= 64)  && m_LocalPattern.matcher( part ).matches();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  validateLocalPart()
}
//  class EmailAddress