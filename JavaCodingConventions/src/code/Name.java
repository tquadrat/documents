import static java.lang.Integer.signum;
import static java.util.FormattableFlags.LEFT_JUSTIFY;

import java.io.Serial;
import java.io.Serializable;
import java.util.Formattable;
import java.util.Formatter;
import java.util.stream.IntStream;

/**
 *  <p>{@summary A &quot;name&quot; is basically a not empty and not blank
 *  instance of a
 *  {@link String}
 *  that does not start and not end with whitespace.}</p>
 *  <p>Instances of this class are immutable.</p>
 *  <p>The class can sub-classed to meet special requirements.</p>
 */
public class Name implements CharSequence, Comparable<Name>, Formattable, Serializable
{
        /*------------*\
    ====** Attributes **==================================================
        \*------------*/
    /**
     *  <p>{@summary The value.}</p>
     *
     *  @serial
     */
    private final String m_Value;

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  value   The value for the name; it may not be {@null}.
     *      Leading and trailing whitespace is stripped, and it may not or
     *      empty afterwards.
     */
    public Name( final String value )
    {
        if( validate( requireNotBlankArgument( value, "value" ).strip() ) )
        {
            m_Value = value;
        }
        else
        {
            throw new IllegalArgumentException( getValidationFailedMessage( value ) );
        }
    }   //  Name()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final char charAt( final int index ) throws IndexOutOfBoundsException
    {
        final var retValue = getValue().charAt( index );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  charAt()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final IntStream chars() { return getValue().chars(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final IntStream codePoints() { return getValue().codePoints(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    @MountPoint( shouldCallSuper = false )
    public int compareTo( final Name o )
    {
        final var retValue = signum( getValue().compareTo( requireNonNullArgument( o, "o" ).getValue() ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  <p>{@summary Compares this object with the textual representation
     *  of a name.}</p>
     *
     *  @param  name The name to compare with this one.
     *  @return A negative integer, zero, or a positive integer as the
     *      name represented by this object is less than, equal to, or
     *      greater than the specified name.
     *  @throws IllegalArgumentException    The provided name is not
     *      valid.
     *
     *  @see #compareTo(Name)
     */
    @MountPoint( shouldCallSuper = false )
    public int compareTo( final String name ) throws IllegalArgumentException
    {
        final var retValue = compareTo( new Name( name ) );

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
        if( !retValue && o instanceof final Name other )
        {
            retValue = getClass().equals( other.getClass() )
                && getValue().equals( other.getValue() );
        }
        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  equals()

    /**
     *  {@inheritDoc}
     */
    @Override
    @MountPoint( shouldCallSuper = false )
    public void formatTo( final Formatter formatter, final int flags, final int width, final int precision )
    {
        formatter.format( pad( getValue(), width, ' ', (flags & LEFT_JUSTIFY) != 0 ? PADDING_RIGHT : PADDING_LEFT, false ) );
    }   //  formatTo()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final void getChars( final int srcBegin, final int srcEnd, final char[] dst, final int dstBegin )
    {
        getValue().getChars( srcBegin, srcEnd, requireNonNullArgument( dst, "dst" ), dstBegin );
    }   //  getChars()

    /**
     *  <p>{@summary Provides the message for the
     *  {@link IllegalArgumentException}
     *  that is issued in case the
     *  {@linkplain #validate(String) validation}
     *  failed.}</p>
     *
     *  @param  value   The argument value.
     *  @return The exception message.
     */
    @MountPoint
    protected String getValidationFailedMessage( final String value )
    {
        final var retValue = "Validation for Name failed because of an illegal value: %s". formatted( value );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  getValidationFailedMessage()

    /**
     *  <p>{@summary Provides access to the internal value.}</p>
     *
     *  @return The value.
     */
    protected final String getValue()
    {
        assert isNotEmptyOrBlank( m_Value ) : "Value is empty or blank";

        //---* Done *-----------------------------------------------------
        return m_Value;
    }   //  getValue()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int hashCode() { return getValue().hashCode(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean isEmpty() { return getValue().isEmpty(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int length() { return getValue().length(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final CharSequence subSequence( final int start, final int end ) throws IndexOutOfBoundsException
    {
        final var retValue = getValue().subSequence( start, end );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  subSequence()

    /**
     *  {@inheritDoc}
     */
    @Override
    @MountPoint( shouldCallSuper = false )
    public String toString() { return getValue(); }

    /**
     *  <p>{@summary Validates the given value further.}</p>
     *  <p>The default implementation does nothing and returns always {@true}.</p>
     *
     *  @param  value   The value to validate.
     *  @return {@true} if the validation is successful, {@false} otherwise.
     */
    @MountPoint( shouldCallSuper = false )
    protected boolean validate( @SuppressWarnings( "unused" ) final String value ) { return true; }
}
//  class Name