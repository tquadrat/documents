import static java.lang.Integer.signum;
import static java.util.FormattableFlags.LEFT_JUSTIFY;

import java.io.Serial;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Formattable;
import java.util.Formatter;
import java.util.stream.IntStream;

/**
 *  <p>{@summary An implementation for a person id.}</p>
 */
public final class PersonID implements CharSequence, Comparable<PersonID>, Formattable, Serializable
{
        /*------------*\
    ====** Attributes **==================================================
        \*------------*/
    /**
     *  <p>{@summary The value.}</p>
     */
    private final String m_Value;

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     */
    private PersonID( final String personID )
    {
        m_Value = personID; // No validation! Validated by caller!
    }   //  personID()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final  char charAt( final int index ) { return m_Value.charAt( index ); }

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
    public final int compareTo( final PersonID o )
    {
        final var retValue = signum( m_Value.compareTo( o.m_Value ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean equals( final Object o )
    {
        var retValue = (this == o );
        if( !retValue && o instanceof PersonID other )
        {
            retValue = m_Value.equals( other.m_Value );
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  equals()

    /**
     *  <p>{@summary Returns the person id in a &quot;pretty-printed&quot;
     *  style.}</p>
     *
     *  @return The &quot;pretty-printed&quot; person id.
     */
    public final String formatted() { return m_Value; }

    /**
     *  {@inheritDoc}
     */
    @Override
    public void formatTo( final Formatter formatter, final int flags, final int width, final int precision )
    {
        requireNonNullArgument( formatter, "formatter" )
            .format(
                pad( formatted(),
                     width, ' ',
                     (flags & LEFT_JUSTIFY) != 0
                         ? PADDING_RIGHT
                         : PADDING_LEFT, false )
            );
    }   //  formatTo()

    /**
     *  <p>{@summary Read a person id from a database record.} It is
     *  guaranteed by the caller that the referenced column value is a
     *  valid person id value.</p>
     *
     *  @param  resultSet   The source
     *      {@link ResultSet}
     *      instance.
     *  @param  columnIndex The column index.
     *  @return The instance of {@class}.
     *  @throws SQLException    The column index is not valid, a database
     *      access error occurs or this method is called on a closed 
     *      result set.
     */
    public static final PersonID fromDatabase( final ResultSet resultSet, final int columnIndex ) throws SQLException
    {
        final var retValue = new PersonID( requireNonNullArgument( resultSet, "resultSet" ).getString( columnIndex ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  fromDatabase()

    /**
     *  <p>{@summary Read a person id from a database record.} It is
     *  guaranteed by the caller that the referenced column value is a
     *  valid person id value.</p>
     *
     *  @param  resultSet   The source
     *      {@link ResultSet}
     *      instance.
     *  @param  columnLabel The column label.
     *  @return The instance of {@class}.
     *  @throws SQLException    The column label is not valid, a database
     *      access error occurs or this method is called on a closed
     *      result set.
     */
    public static final PersonID fromDatabase( final ResultSet resultSet, final String columnLabel ) throws SQLException
    {
        final var retValue = new PersonID( requireNonNullArgument( resultSet, "resultSet" ).getString( requireNotBlankArgument( columnLabel, "columnLabel" ) ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  fromDatabase()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final void getChars( final int srcBegin, final int srcEnd, final char[] dst, final int dstBegin )
    {
        m_Value.getChars( srcBegin, srcEnd, dst, dstBegin );
    }   //  getChars()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int hashCode() { return m_Value.hashCode(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean isEmpty() { return false; }

    /**
     *  <p>{@summary Performs the validation for the given person id.}</p>
     *
     *  @param  personID    The person id to be validated.
     *  @return {@true} if the given person id is valid, otherwise
     *      {@false}.
     */
    public static final boolean isValid( final String personID )
    {
        boolean retValue = false;

        /*
         * Perform some very complex validation steps, including some
         * queries to external systems with very bad response times …
         */

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  isValid()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int length() { return m_Value.length(); }

    /**
     *  <p>{@summary Creates an instance of {@class} from the given person
     *  id.}</p>
     *
     *  @param  personID    The person id.
     *  @return The instance of {@class}.
     *  @throws IllegalArgumentException    The given person id is
     *      invalid.
     */
    public static final PersonID of( final String personID )
    {
        final var retValue = new PersonID( validate( personID ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  of()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final CharSequence subSequence( final int start, final int end )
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
     *  <p>{@summary Performs the validation for the given person id.}</p>
     *
     *  @param  personID    The person id to be validated.
     *  @return The given person id if it is valid.
     *  @throws IllegalArgumentException    The given person id is
     *      invalid.
     */
    private static final String validate( final String personID ) throws IllegalArgumentException
    {
        if( !isValid( personID) ) throw new IllegalArgumentException( "personID is invalid" );

        //---* Done *-----------------------------------------------------
        return personID;
    }   //  validate()
}
//  class PersonID