import static java.lang.Integer.max;
import static java.lang.String.format;
import static java.math.RoundingMode.UP;
import static java.util.FormattableFlags.LEFT_JUSTIFY;

import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Formattable;
import java.util.Formatter;
import java.util.IllegalFormatException;
import java.util.Locale;

/**
 *  <p>{@summary The definition for a value with a dimension.}</p>
 *  <p>Although the unit for the dimension may be changed, instances of
 *  classes implementing this interface can be assumed to be immutable as
 *  the <i>value</i> remains always the same. So at least the results of
 *  the methods
 *  {@link #equals(Object)},
 *  {@link #hashCode()},
 *  and
 *  {@link #compareTo(DimensionedValue)}
 *  will remain always the same
 *  (while the results from
 *  {@link #toString()}
 *  may differ after a call to
 *  {@link #setUnit(Dimension)}).</p>
 *  <p>All concrete (non-abstract) implementations of this interface
 *  should be {@code final}.</p>
 *
 *  @param  <D> The dimension.
 */
public sealed interface DimensionedValue<D extends Dimension> extends Cloneable, Comparable<DimensionedValue<D>>, Formattable, Serializable
    permits ValueBase
{
        /*-----------*\
    ====** Constants **===================================================
        \*-----------*/
    /**
     *  <p>{@summary The
     *  {@link MathContext}
     *  that is used for the dimensioned value classes.}</p>
     *  <p>It uses 34 digits and the
     *  {@link java.math.RoundingMode}
     *  {@link java.math.RoundingMode#UP}.</p>
     */
    public static final MathContext VALUE_MATH_CONTEXT = new MathContext( 34, UP );

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  <p>{@summary Returns the base unit of the dimension for the
     *  value.}</p>
     *
     *  @return The base unit.
     */
    public default D baseUnit()
    {
        @SuppressWarnings( "unchecked" )
        final var retValue = (D) getUnit().baseUnit();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  baseUnit()

    /**
     *  <p>{@summary Returns the base value (this value, converted to the
     *  base unit).}</p>
     *
     *  @return The numerical value as for the base unit.
     *
     *  @see #convert(Dimension)
     */
    public BigDecimal baseValue();

    /**
     *  <p>{@summary Creates a new copy of this value.}</p>
     *
     *  @return The copy.
     */
    public DimensionedValue<D> clone();

    /**
     *  {@inheritDoc}
     *  <p>The comparison is made based on the
     *  {@link #baseValue()}.</p>
     */
    @Override
    public default int compareTo( final DimensionedValue<D> other )
    {
        final var retValue = Integer.signum( baseValue().compareTo( requireNonNullArgument( other, "other" ).baseValue() ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  <p>{@summary Converts this value to the given unit and returns the
     *  numerical value.}</p>
     *
     *  @param  unit    The unit.
     *  @return The numerical value of this instance, based on the
     *      provided unit.
     *
     *  @see #baseValue()
     */
    public default BigDecimal convert( final D unit )
    {
        final var conversion = requireNonNullArgument( unit, "unit" ).fromBase();
        final var retValue = conversion.apply( baseValue() ).stripTrailingZeros();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  convert()

    /**
     *  <p>{@summary Creates a new copy of this value.}</p>
     *
     *  @return The copy.
     *
     *  @see Object#clone()
     */
    public DimensionedValue<D> copy();

    /**
     *  <p>{@summary Creates a new copy of this value.}</p>
     *
     *  @param  unit    The unit for the new copy.
     *  @return The copy.
     *
     *  @see Object#clone()
     */
    public DimensionedValue<D> copy( final D unit );

    /**
     *  <p>{@summary Divides the value by a dimension-less value and
     *  returns the result without changing this instance.}</p>
     *
     *  @param  divisor The divisor.
     *  @return The new value.
     */
    public default DimensionedValue<D> divide( final BigDecimal divisor )
    {
        final var retValue = newInstance( getUnit(), value().divide( requireNonNullArgument( divisor, "divisor" ), VALUE_MATH_CONTEXT ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  divide()

    /**
     *  <p>{@summary Divides the value by a dimension-less value and
     *  returns the result without changing this instance.}</p>
     *
     *  @param  divisor The divisor.
     *  @return The new value.
     */
    public default DimensionedValue<D> divide( final Number divisor )
    {
        final var retValue = divide( new BigDecimal( requireNonNullArgument( divisor, "divisor" ).toString() ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  divide()

    /**
     *  <p>{@summary Divides the value by a dimension-less value and
     *  returns the result without changing this instance.}</p>
     *
     *  @param  divisor The divisor; it must be possible to parse the
     *      given String into a
     *      {@link BigDecimal}.
     *  @return The new value.
     *  @throws NumberFormatException   The provided value cannot be
     *      converted into a {@code BigDecimal}.
     *
     *  @see BigDecimal#BigDecimal(String)
     */
    public default DimensionedValue<D> divide( final String divisor )
    {
        final var retValue = divide( new BigDecimal( requireNonNullArgument( divisor, "divisor" ) ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  divide()

    /**
     *  {@inheritDoc}
     *  <p>Two instances of a class implementing this interface are equals
     *  if they are of the <i>same</i> class and if their values,
     *  converted to the base dimension, are equals.</p>
     *
     *  @param  o   The other value.
     *  @return {@true} if they are equal, {@false} if not.
     *
     *  @see Dimension#baseUnit()
     */
    @Override
    public boolean equals( final Object o );

    /**
     *  {@inheritDoc}
     *  <p>The precision is applied to the numerical part only. The width
     *  includes the
     *  {@linkplain Dimension#unitSymbol() unit symbol},
     *  too.</p>
     *
     *  @note In case the {@code formatter} argument is {@null}, this
     *      method throws a {@code NullPointerException} and <i>not</i>
     *      the usual {@code NullArgumentException}, because this method
     *      is usually called by instances of {@code java.util.Formatter},
     *      and those do not know about our special exceptions.
     *
     *  @throws NullPointerException    The {@code formatter} argument is
     *      {@null}.
     *
     *  @see Formatter
     */
    @SuppressWarnings( "ProhibitedExceptionThrown" )
    @Override
    public default void formatTo( final Formatter formatter, final int flags, final int width, final int precision )
    {
        if( isNull( formatter ) ) throw new NullPointerException( "formatter is null" );

        var s = toString( width, precision );
        final var len = s.length();

        if( ((flags & LEFT_JUSTIFY) == LEFT_JUSTIFY) && (width > len) )
        {
            s = s.concat( " ".repeat( width - len ) );
        }

        /*
         * We do not use Formatter.out().append() because we do not know
         * how to handle the IOException that could be thrown from
         * Appendable.append(). Using Formatter.format() assumes that
         * Formatter knows …
         */
        formatter.format( "%s", s );
    }   //  formatTo()

    /**
     *  <p>{@summary Returns the unit for the value.}</p>
     *
     *  @return The unit.
     */
    public D getUnit();

    /**
     *  {@inheritDoc}
     *  <p>The hash code is based on the
     *  {@linkplain #baseValue() base value}
     *  and
     *  {@linkplain #baseUnit() base unit}
     *  only.</p>
     */
    @Override
    public int hashCode();

    /**
     *  <p>{@summary Multiplies the value by a dimension-less value and
     *  returns the result without changing this instance.}</p>
     *
     *  @param  multiplicand The multiplier.
     *  @return The new value.
     */
    public default DimensionedValue<D> multiply( final BigDecimal multiplicand )
    {
        final var retValue = newInstance( getUnit(), value().multiply( requireNonNullArgument( multiplicand, "multiplicand" ) ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  multiply()

    /**
     *  <p>{@summary Multiplies the value by a dimension-less value and
     *  returns the result without changing this instance.}</p>
     *
     *  @param  multiplicand The multiplier.
     *  @return The new value.
     */
    public default DimensionedValue<D> multiply( final Number multiplicand )
    {
        final var newValue = multiply( new BigDecimal( requireNonNullArgument( multiplicand, "multiplicand" ).toString() ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  multiply()

    /**
     *  <p>{@summary Multiplies the value by a dimension-less value and
     *  returns the result without changing this instance.}</p>
     *
     *  @param  multiplicand The multiplier; it must be possible to parse
     *      the given String into a
     *      {@link BigDecimal}.
     *  @return The new value.
     *  @throws NumberFormatException   The provided value cannot be
     *      converted into a {@code BigDecimal}.
     *
     *  @see BigDecimal#BigDecimal(String)
     */
    public default DimensionedValue<D> multiply( final String multiplicand )
    {
        final var retValue = multiply( new BigDecimal( requireNonNullArgument( multiplicand, "multiplicand" ) ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  multiply()

    /**
     *  <p>{@summary Creates an instance for the class.}</p>
     *
     *  @param  dimension   The dimension for the new instance.
     *  @param  value   The value for the new instance.
     *  @return The new instance.
     */
    public default DimensionedValue<D> newInstance( final D dimension, final BigDecimal value )
    {
        final DimensionedValue<D> retValue;

        try
        {
            //---* Let's get the constructor *----------------------------
            final Constructor<DimensionedValue<D>> constructor;
            if( requireNonNullArgument( dimension, "dimension" ) instanceof final Enum<?> enumConstant )
            {
                final var enumClass = enumConstant.getDeclaringClass();
                constructor = (Constructor<DimensionedValue<D>>) getClass().getConstructor( enumClass, BigDecimal.class );
            }
            else
            {
                throw new IllegalArgumentException( "Invalid type for 'dimension': %s".formatted( dimension.getClass().getName() ) );
            }

            //---* Create the new value *---------------------------------
            retValue = constructor.newInstance( dimension, requireNonNullArgument( value, "value" ) );
        }
        catch( final NoSuchMethodException | SecurityException | InstantiationException | IllegalAccessException | InvocationTargetException e )
        {
            throw new UnlikelyExceptionError( e );
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  newInstance()

    /**
     *  <p>{@summary Applies another unit for the value.} This does not
     *  affect the results of
     *  {@link #equals(Object)},
     *  {@link #hashCode()}}
     *  and
     *  {@link #compareTo(DimensionedValue)},
     *  nor that of
     *  {@link #baseValue()}.</p>
     *
     *  @param  unit    The new unit.
     *  @return A reference to this value.
     */
    public DimensionedValue<D> setUnit( D unit );

    /**
     *  <p>{@summary Creates a new instance with the sum of this and the
     *  given value, and returns that.}</p>
     *
     *  @param  unit    The unit for the new instance.
     *  @param  summand The value to add.
     *  @return The instance with the sum.
     */
    public default DimensionedValue<D> sum( final D unit, final DimensionedValue<D> summand )
    {
        final var newValue = sum( summand );
        final var retValue = newValue.setUnit( unit );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  sum()

    /**
     *  <p>{@summary Creates a new instance with the sum of this and the
     *  given value, and returns that. The unit for the new instance is
     *  that of this instance.}</p>
     *
     *  @param  summand The value to add.
     *  @return The instance with the sum.
     */
    public default DimensionedValue<D> sum( final DimensionedValue<D> summand )
    {
        final var newValue = baseValue().add( requireNonNullArgument( summand, "summand" ).baseValue(), VALUE_MATH_CONTEXT );
        final var retValue = newInstance( baseUnit(), newValue );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   // sum()

    /**
     *  <p>{@summary Returns the String representation for this value};
     *  usually, this is in the format &quot;{@code 4.5 m}&quot;.</p>
     *  <p>The precision for the mantissa is
     *  provided by the
     *  {@linkplain Dimension#getPrecision() unit}.</p>
     *  <p>If more control over the output format is required, see
     *  {@link #toString(int,int)}.</p>
     */
    @Override
    public String toString();

    /**
     *  <p>{@summary Provides a String representation of this value} for
     *  the given
     *  {@link Locale}
     *  that determines the decimal separator.</p>
     *  <p>The precision is applied to the numerical part only. The width
     *  includes the
     *  {@linkplain Dimension#unitSymbol() unit symbol}, too.</p>
     *
     *  @param  locale  The locale to use.
     *  @param  width   The minimum number of characters to be written to
     *      the output. If the length of the converted value is less than
     *      the width then the output will be padded by '&nbsp;' until the
     *      total number of characters equals width. The padding is at the
     *      beginning, as numerical values are usually right justified. If
     *      {@code width} is -1 then there is no minimum.
     *  @param  precision   The number of digits for the mantissa of the
     *      value. If {@code precision} is -1 then there is no explicit
     *      limit on the size of the mantissa.
     *  @return The String representation for this value.
     */
    public default String toString( final Locale locale, final int width, final int precision )
    {
        final var retValue = toString( locale, width, precision, false );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  toString()

    /**
     *  <p>{@summary Provides a String representation of this value} for
     *  the given
     *  {@link Locale}
     *  that determines the decimal separator.</p>
     *  <p>The precision is applied to the numerical part only. The width
     *  includes the
     *  {@linkplain Dimension#unitSymbol() unit symbol}, too.</p>
     *
     *  @param  locale  The locale to use.
     *  @param  width   The minimum number of characters to be written to
     *      the output. If the length of the converted value is less than
     *      the width then the output will be padded by '&nbsp;' until the
     *      total number of characters equals width. The padding is at the
     *      beginning, as numerical values are usually right justified. If
     *      {@code width} is -1 then there is no minimum.
     *  @param  precision   The number of digits for the mantissa of the
     *      value. If {@code precision} is -1 then there is no explicit
     *      limit on the size of the mantissa.
     *  @param  useNiceUnit {@true} if the method
     *      {@link Dimension#unitSymbolForPrinting() unitSymbolForPrinting()}
     *      should be used to retrieve the unit symbol, {@false} if the
     *      usual one is sufficient.
     *  @return The String representation for this value.
     */
    public default String toString( final Locale locale, final int width, final int precision, final boolean useNiceUnit )
    {
        final var unitSymbol = useNiceUnit ? getUnit().unitSymbolForPrinting() : getUnit().unitSymbol();
        final var effectiveWidth = width - unitSymbol.length() - 1;

        final var format = new StringBuilder( "%" );
        if( effectiveWidth > 0 ) format.append( effectiveWidth );
        if( precision >= 0 ) format.append( "." ).append( max( 0, precision ) );
        format.append( "f %s" );

        final var retValue = format( requireNonNullArgument( locale, "locale" ), format.toString(), value(), unitSymbol );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  toString()

    /**
     *  <p>{@summary Provides a String representation of this value} for
     *  the
     *  {@linkplain Locale#getDefault() default Locale},
     *  that determines the decimal separator.</p>
     *  <p>The precision is applied to the numerical part only. The width
     *  includes the
     *  {@linkplain Dimension#unitSymbol() unit symbol}, too.</p>
     *
     *  @param  width   The minimum number of characters to be written to
     *      the output. If the length of the converted value is less than
     *      the width then the output will be padded by '&nbsp;' until the
     *      total number of characters equals width. The padding is at the
     *      beginning, as numerical values are usually right justified. If
     *      {@code width} is -1 then there is no minimum.
     *  @param  precision – The number of digits for the mantissa of the
     *      value. If {@code precision} is -1 then there is no explicit
     *      limit on the size of the mantissa.
     *  @return The String representation for this value.
     */
    public default String toString( final int width, final int precision )
    {
        final var retValue = toString( Locale.getDefault(), width, precision );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  toString()

    /**
     *  <p>{@summary Provides a String representation of this value}, in
     *  the format that is defined by the provided format String.</p>
     *  <p>That format String must contain exactly one '%f' tag and one
     *  '%s' tag; the first takes the numerical value, the second the
     *  unit.</p>
     *  <p>The provided
     *  {@link Locale}
     *  determines the decimal separator and the optional thousands'
     *  separator.</p>
     *
     *  @param  locale  The locale to use.
     *  @param  format  The format String.
     *  @param  useNiceUnit {@true} if the method
     *      {@link Dimension#unitSymbolForPrinting() unitSymbolForPrinting()}
     *      should be used to retrieve the unit symbol, {@false} if the
     *      usual one is sufficient.
     *  @return The String representation for this value.
     *  @throws IllegalFormatException  The provided format String is
     *      invalid.
     *
     *  @see Formatter
     */
    public default String toString( final Locale locale, final String format, final boolean useNiceUnit ) throws IllegalFormatException
    {
        final var unitSymbol = useNiceUnit ? getUnit().unitSymbolForPrinting() : getUnit().unitSymbol();
        final var retValue = format( requireNonNullArgument( locale, "locale" ), requireNotEmptyArgument( format, "format" ), value(), unitSymbol );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  toString()

    /**
     *  <p>{@summary Returns the numerical value.}</p>
     *
     *  @return The numerical value, based on current dimension.
     */
    public default BigDecimal value() { return convert( getUnit() ); }
}
//  interface DimensionedValue