import static java.lang.String.format;
import static java.util.Arrays.stream;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.function.BiPredicate;
import java.util.function.UnaryOperator;

/**
 *  <p>{@summary A value class for temperatures.}</p>
 */
public final class Temperature extends ValueBase<Unit,Temperature>
{
        /*---------------*\
    ====** Inner Classes **===============================================
        \*---------------*/
    /**
     *  <p>{@summary The various instances of temperature units 
     *  &hellip;}</p>
     */
    public enum Unit implements Dimension
    {
            /*------------------*\
        ====** Enum Declaration **========================================
            \*------------------*/
        /**
         *  <p>{@summary Kelvin.}</p>
         */
        @Text
        (
            description = "Kelvin",
            translations =
            {
                @Translation( language = "de", text = "Kelvin" ),
                @Translation( language = "en", text = "Kelvin" )
            }
        )
        KELVIN( kelvinValue -> kelvinValue, kelvinValue -> kelvinValue, "K", 2 ),

        /**
         *  <p>{@summary Celsius.}</p>
         */
        @Text
        (
            description = "Celsius",
            translations =
            {
                @Translation( language = "de", text = "Grad Celsius" ),
                @Translation( language = "en", text = "Celsius" )
            }
        )
        CELSIUS( kelvinValue -> kelvinValue.subtract( V273 ), celsiusValue -> celsiusValue.add( V273 ), "C", 1 )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final String unitSymbolForPrinting() { return "\u00B0C"; }
        },

        /**
         *  <p>{@summary Fahrenheit}</p>
         */
        @Text
        (
            description = "Fahrenheit",
            translations =
            {
                @Translation( language = "de", text = "Grad Fahrenheit" ),
                @Translation( language = "en", text = "Fahrenheit" )
            }
        )
        FAHRENHEIT( kelvinValue -> kelvinValue.subtract( V273 ).divide( V5t9, VALUE_MATH_CONTEXT ).add( V32 ), fahrenheitValue -> fahrenheitValue.subtract( V32 ).multiply( V5t9 ).add( V273 ), "F" )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final String unitSymbolForPrinting() { return "\u00B0F"; }
        },

        /**
         *  <p>{@summary Rankine.}</p>
         */
        @Text
        (
            description = "Rankine",
            translations =
            {
                @Translation( language = "de", text = "Grad Rankine" ),
                @Translation( language = "en", text = "Rankine" )
            }
        )
        RANKINE( kelvinValue -> kelvinValue.multiply( BigDecimal.valueOf( 9 ) ).divide( BigDecimal.valueOf( 5 ), VALUE_MATH_CONTEXT ), rankineValue -> rankineValue.multiply( BigDecimal.valueOf( 5 ) ).divide( BigDecimal.valueOf( 9 ), VALUE_MATH_CONTEXT ), "Ra", 1 )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final String unitSymbolForPrinting() { return "\u00B0Ra"; }
        },

        /**
         *  <p>{@summary Delisle.}</p>
         */
        @Text
        (
            description = "Delisle",
            translations =
            {
                @Translation( language = "de", text = "Grad Delisle" ),
                @Translation( language = "en", text = "Delisle" )
            }
        )
        DELISLE( kelvinValue -> kelvinValue.subtract( V273 ).multiply( V1p5 ).subtract( V100 ), delisleValue -> delisleValue.add( V100 ).divide( V1p5, VALUE_MATH_CONTEXT ).add( V273 ) ,"De", 1 )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final String unitSymbolForPrinting() { return "\u00B0De"; }
        },

        /**
         *  <p>{@summary Réaumur.}</p>
         */
        @Text
        (
            description = "Réaumur",
            translations =
            {
                @Translation( language = "de", text = "Grad Réaumur" ),
                @Translation( language = "en", text = "Réaumur" )
            }
        )
        REAUMUR( kelvinValue -> kelvinValue.subtract( V273 ).multiply( V0p8 ), reaumurValue -> reaumurValue.divide( V0p8, VALUE_MATH_CONTEXT ).add( V273 ),"Re" )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final String unitSymbolForPrinting() { return "\u00B0Ré"; }
        },

        /**
         *  <p>{@summary Newton.}</p>
         *  <p>Yes, there is really a unit &quot;<i>Newton</i>&quot; for
         *  temperatures! It was introduced by Isaac Newton at the
         *  beginning of the 18<sup>th</sup> century, but was not well
         *  established.</p>
         */
        @Text
        (
            description = "Newton",
            translations =
            {
                @Translation( language = "de", text = "Grad Newton" ),
                @Translation( language = "en", text = "Newton" )
            }
        )
        NEWTON( kelvinValue -> kelvinValue.subtract( V273 ).multiply( V1t3 ), newtonValue -> newtonValue.divide( V1t3, VALUE_MATH_CONTEXT ).add( V273 ),"N" )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final String unitSymbolForPrinting() { return "\u00b0N"; }
        },

        /**
         *  <p>{@summary R&oslash;mer.}</p>
         */
        @SuppressWarnings( {"NonAsciiCharacters", "FieldNamingConvention"} )
        @Text
        (
            description = "R\u00f8mer",
            translations =
            {
                @Translation( language = "de", text = "Grad R\u00f8mer" ),
                @Translation( language = "en", text = "R\u00f8mer" )
            }
        )
        ROMER( kelvinValue -> kelvinValue.subtract( V273 ).multiply( V0t525 ).add( V7p5 ), romerValue -> romerValue.subtract( V7p5 ).divide( V0t525, VALUE_MATH_CONTEXT ).add( V273 ), "Ro" )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final String unitSymbolForPrinting() { return "\00b0Rø"; }
        };

            /*------------*\
        ====** Attributes **==============================================
            \*------------*/
        /**
         *  <p>{@summary The conversion for the given value from Kelvin
         *  to this unit.}</p>
         */
        private final UnaryOperator<BigDecimal> m_FromKelvin;

        /**
         *  <p>{@summary The conversion for the given value from this unit
         *  to Kelvin.}</p>
         */
        private final UnaryOperator<BigDecimal> m_ToKelvin;

        /**
         *  <p>{@summary The default precision.}</p>
         */
        private final int m_Precision;

        /**
         *  <p>{@summary The unit string.}</p>
         */
        private final String m_UnitSymbol;

            /*--------------*\
        ====** Constructors **============================================
            \*--------------*/
        /**
         *  <p>{@summary Creates a new {@class} instance, with a default
         *  precision of zero mantissa digits.}</p>
         *
         *  @param  fromKelvin  The conversion from Kelvin.
         *  @param  toKelvin    The conversion to Kelvin.
         *  @param  unitSymbol    The unit symbol String.
         */
        private Unit( final UnaryOperator<BigDecimal> fromKelvin, final UnaryOperator<BigDecimal> toKelvin, final String unitSymbol )
        {
            this( fromKelvin, toKelvin, unitSymbol, 0 );
        }   //  Temperature()

        /**
         *  <p>{@summary {@constructor}}</p>
         *
         *  @param  fromKelvin  The conversion from Kelvin.
         *  @param  toKelvin    The conversion to Kelvin.
         *  @param  unitSymbol    The unit symbol String.
         *  @param  precision   The default precision.
         */
        private Unit( final UnaryOperator<BigDecimal> fromKelvin, final UnaryOperator<BigDecimal> toKelvin, final String unitSymbol, final int precision )
        {
            m_FromKelvin = fromKelvin;
            m_ToKelvin = toKelvin;
            m_UnitSymbol = unitSymbol;
            m_Precision = precision;
        }   //  Temperature()

            /*---------*\
        ====** Methods **=================================================
            \*---------*/
        /**
         *  {@inheritDoc}
         */
        @SuppressWarnings( "unchecked" )
        @Override
        public final Unit baseUnit() { return KELVIN; }

        /**
         *  {@inheritDoc}
         */
        @Override
        public final UnaryOperator<BigDecimal> fromBase() { return m_FromKelvin; }

        /**
         *  {@inheritDoc}
         */
        @Override
        public final int getPrecision() { return m_Precision; }

        /**
         *  {@inheritDoc}
         */
        @Override
        public final UnaryOperator<BigDecimal> toBase() { return m_ToKelvin; }

        /**
         *  {@inheritDoc}
         */
        @Override
        public final String toString()
        {
            final var retValue = retrieveName( this );

            //---* Done *-------------------------------------------------
            return retValue;
        }   //  toString()

        /**
         *  {@inheritDoc}
         */
        @Override
        public final String unitSymbol() { return m_UnitSymbol; }

        /**
         *  <p>{@summary Returns the {@class} instance for the given unit
         *  symbol.}</p>
         *
         *  @param  unitSymbol  The unit symbol.
         *  @return The respective instance.
         *  @throws IllegalArgumentException    The given unit is unknown.
         */
        public static final Unit forUnit( final String unitSymbol ) throws IllegalArgumentException
        {
            requireNotEmptyArgument( unitSymbol, "unitSymbol" );

            final var retValue = stream( values() )
                .filter( v -> v.unitSymbol().equals( unitSymbol ) )
                .findFirst()
                .orElseThrow( () -> new IllegalArgumentException( format( MSG_UnknownUnit, unitSymbol ) ) );

            //---* Done *--------------------------------------------------
            return retValue;
        }   //  forUnit()
    }
    //  enum Unit

        /*-----------*\
    ====** Constants **===================================================
        \*-----------*/
    /**
     *  <p>{@summary The validator for temperatures.}</p>
     *  <p>A temperature in Kelvin may not be less than 0.</p>
     */
    private static final BiPredicate<Unit, BigDecimal> TEMPERATURE_VALIDATOR = ( _, value) -> !(value.signum() < 0);

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  dimension   The dimension.
     *  @param  value   The value.
     */
    public Temperature( final Unit dimension, final BigDecimal value )
    {
        //---* Daddy's performing the null check ... *--------------------
        super( dimension, value, TEMPERATURE_VALIDATOR );
    }   //  TemperatureValue()

    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  dimension   The dimension.
     *  @param  value   The value; it must be possible to parse the given
     *      String into a
     *      {@link BigDecimal}.
     *  @throws NumberFormatException   The provided value cannot be
     *      converted into a {@code BigDecimal}.
     */
    public Temperature( final Unit dimension, final String value ) throws NumberFormatException
    {
        //---* Daddy's performing the null check ... *--------------------
        super( dimension, value, TEMPERATURE_VALIDATOR );
    }   //  TemperatureValue()

    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  <N> The type of {@code value}.
     *  @param  dimension   The dimension.
     *  @param  value   The value.
     */
    public <N extends Number> Temperature( final Unit dimension, final N value )
    {
        //---* Daddy's performing the null check ... *--------------------
        super( dimension, value, TEMPERATURE_VALIDATOR );
    }   //  TemperatureValue()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final Temperature clone()
    {
        @SuppressWarnings( "cast" )
        final var retValue = super.clone();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  clone()
}
//  class Temperature

/*
 *  End of File
 */