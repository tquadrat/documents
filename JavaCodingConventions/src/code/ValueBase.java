import static java.lang.String.format;
import static java.util.Locale.ROOT;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.function.BiPredicate;

/**
 *  <p>{@summary An abstract base implementation for the interface
 *  {@link DimensionedValue}
 *  that is intended as the base for concrete implementations of value
 *  types.}</p>
 *  <p>The {@code validator} argument of the constructors is an instance
 *  of
 *  {@link BiPredicate}
 *  that takes the
 *  {@linkplain Dimension unit}
 *  with that the instance is initialised, and the value, converted to the
 *  base unit. It returns {@true} if the given combination is valid,
 *  otherwise it returns {@false}.</p>
 *
 *  @param  <D> The dimension.
 *  @param  <I> The implementing type.
 */
public abstract non-sealed class ValueBase<D extends Dimension, I extends DimensionedValue<D>> implements DimensionedValue<D>
{
        /*-----------*\
    ====** Constants **===================================================
        \*-----------*/
    /**
     *  <p>{@summary The default validator.}</p>
     */
    @SuppressWarnings( "rawtypes" )
    protected static final BiPredicate DEFAULT_VALIDATOR = ( _, _ ) -> true;

        /*------------*\
    ====** Attributes **==================================================
        \*------------*/
    /**
     *  <p>{@summary The unit for the value.}</p>
     *
     *  @serial
     */
    private D m_Unit;

    /**
     *  <p>{@summary The validation function.}</p>
     *
     *  @serial
     */
    private final BiPredicate<D,BigDecimal> m_Validator;

    /**
     *  <p>{@summary The numerical value for this instance.}</p>
     *
     *  @serial
     */
    private final BigDecimal m_Value;

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  unit   The unit.
     *  @param  value   The value.
     *  @param  validator   The validator function; can be {@null}.
     */
    protected ValueBase( final D unit, final BigDecimal value, final BiPredicate<D,BigDecimal> validator )
    {
        requireNonNullArgument( value, "value" );
        m_Unit = requireNonNullArgument( unit, "unit" );
        final var conversion = m_Unit.toBase();
        m_Validator = mapFromNull( validator, DEFAULT_VALIDATOR );
        final var converted = conversion.apply( value );
        m_Value = validate( converted ).stripTrailingZeros();
    }   //  ValueBase()

    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  unit   The unit.
     *  @param  value   The value; it must be possible to parse the given
     *      String into a
     *      {@link BigDecimal}.
     *  @param  validator   The validator function; can be {@null}.
     *  @throws NumberFormatException   The provided value cannot be
     *      converted into a {@code BigDecimal}.
     */
    protected ValueBase( final D unit, final String value, final BiPredicate<D,BigDecimal> validator ) throws NumberFormatException
    {
        this( unit, new BigDecimal( requireNotBlankArgument( value, "value" ) ), validator );
    }   //  ValueBase()

    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  <N> The type of {@code value}.
     *  @param  unit   The unit.
     *  @param  value   The value.
     *  @param  validator   The validator function; can be {@null}.
     */
    protected <N extends Number> ValueBase( final D unit, final N value, final BiPredicate<D,BigDecimal> validator )
    {
        this( unit, new BigDecimal( requireNonNullArgument( value, "value" ).toString() ), validator );
    }   //  ValueBase()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final BigDecimal baseValue() { return m_Value; }

    /**
     *  {@inheritDoc}
     */
    @Override
    public I clone()
    {
        final I retValue;
        try
        {
            @SuppressWarnings( "unchecked" )
            final var clone = (I) super.clone();
            retValue = clone;
        }
        catch( final CloneNotSupportedException e )
        {
            throw new UnlikelyExceptionError( e );
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  clone()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final I copy()
    {
        final var retValue = clone();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  copy()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final I copy( final D unit )
    {
        final var retValue = copy();
        retValue.setUnit( unit ); // Does the null check ...

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  copy()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean equals( final Object obj )
    {
        var retValue = this == obj;
        if( !retValue && (obj instanceof final ValueBase<?,?> other ) )
        {
            if( baseUnit() == other.baseUnit() )
            {
                retValue = baseValue().compareTo( other.baseValue() ) == 0;
            }
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  equals()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final D getUnit() { return m_Unit; }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int hashCode() { return hash( baseValue(), baseUnit() ); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final I setUnit( final D dimension )
    {
        m_Unit = requireNonNullArgument( dimension, "dimension" );
        @SuppressWarnings( "unchecked" )
        final var retValue = (I) this;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  setUnit()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final String toString() { return format( ROOT, "%s %s", convert( m_Unit ).toString(), m_Unit.unitSymbol() ); }

    /**
     *  <p>{@summary Validates the given value, based on the type of the
     *  dimension.}</p>
     *  <p>This method will be called by the constructors always with the
     *  {@linkplain #baseUnit() base unit}
     *  value just before the value will be initialised.</p>
     *
     *  @param  value   The value in base units.
     *  @return The value.
     *  @throws IllegalArgumentException    The validation failed.
     */
    private final BigDecimal validate( final BigDecimal value ) throws IllegalArgumentException
    {
        if( !m_Validator.test( m_Unit, requireNonNullArgument( value, "value" ) ) )
        {
            //noinspection CallToNumericToString
            throw new IllegalArgumentException( """
````````````````Value %3$ss is invalid for "%2$s" (base unit: %1$s)\
````````````````""".formatted( m_Unit.baseUnit().name(), m_Unit.name(), value.toString() ) );
        }

        //---* Done *-----------------------------------------------------
        return value;
    }   //  validate()
}
//  class ValueBase