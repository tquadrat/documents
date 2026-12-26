import static java.lang.String.format;
import static java.util.Arrays.stream;

import java.io.Serial;
import java.math.BigDecimal;

/**
 *  <p>{@summary A value class for lengths.}</p>
 */
public final class Length extends ValueBase<Unit,Length>
{
        /*---------------*\
    ====** Inner Classes **===============================================
        \*---------------*/
    /**
     *  <p>{@summary The various instances of length units &hellip;}</p>
     */
    public enum Unit implements DimensionWithLinearConversion
    {
            /*------------------*\
        ====** Enum Declaration **========================================
            \*------------------*/
        /**
         *  <p>{@summary An &#x00C5;ngström.}</p>
         */
        ÅNGSTRÖM( new BigDecimal( "0.0000000001" ), "\u212B" ),

        /**
         *  <p>{@summary A nanometer.}</p>
         */
        NANOMETER( new BigDecimal( "0.000000001" ), "nm" ),

        /**
         *  <p>{@summary A mikrometer.}</p>
         */
        MICROMETER( new BigDecimal( "0.000001" ), "\u00B5m" ),

        /**
         *  <p>{@summary A typographical dot.}</p>
         */
        PICA( new BigDecimal( "0.0003527777777778" ), "pica", 1 ),

        /**
         *  <p>{@summary A millimeter.}</p>
         */
        MILLIMETER( new BigDecimal( "0.001" ), "mm" ),

        /**
         *  <p>{@summary A centimeter.}</p>
         */
        CENTIMETER( new BigDecimal( "0.01" ), "cm", 1 ),

        /**
         *  <p>{@summary An inch.}</p>
         */
        INCH( new BigDecimal( "0.0254" ), "in." ),

        /**
         *  <p>{@summary A decimeter.}</p>
         */
        DECIMETER( new BigDecimal( "0.1" ), "dm" ),

        /**
         *  <p>{@summary A foot (12
         *  {@linkplain #INCH inch}).}</p>
         */
        FOOT( INCH.factor().multiply( BigDecimal.valueOf( 12L ) ), "ft." ),

        /**
         *  <p>{@summary A yard (3
         *  {@linkplain #FOOT feet}).}</p>
         */
        YARD( FOOT.factor().multiply( BigDecimal.valueOf( 3L ) ), "yd." ),

        /**
         *  <p>{@summary A meter.}</p>
         */
        METER( BigDecimal.ONE, "m", 1 ),

        /**
         *  <p>{@summary A nautical or sea mile.}</p>
         */
        NAUTICAL_MILE( BigDecimal.valueOf( 1852L ), "NM" ),

        /**
         *  <p>{@summary A fathom.}</p>
         */
        FATHOM( NAUTICAL_MILE.factor().divide( BigDecimal.valueOf( 1000L ), VALUE_MATH_CONTEXT ), "fth." ),

        /**
         *  <p>{@summary A cable length (1/10 of a
         *  {@linkplain #NAUTICAL_MILE sea mile}
         *  or 100
         *  {@linkplain #FATHOM fathom}).}</p>
         */
        CABLE( FATHOM.factor().multiply( BigDecimal.valueOf( 100L ) ), "cbl." ),

        /**
         *  <p>{@summary A kilometer.}</p>
         */
        KILOMETER( BigDecimal.valueOf( 1_000 ), "km", 1 ),

        /**
         *  <p>{@summary A mile (1760 yard).}</p>
         */
        MILE( YARD.factor().multiply( BigDecimal.valueOf( 1760L ) ), "mi." ),

        /**
         *  <p>{@summary An astronomical unit.}</p>
         */
        ASTRONOMICAL_UNIT( new BigDecimal( "149597870700.0" ), "AU", 1 ),

        /**
         *  <p>{@summary A light year.}</p>
         */
        LIGHTYEAR( new BigDecimal( "9460730472580800.0" ), "ly" ),

        /**
         *  <p>{@summary A parsec, according to the definition of the
         *  IAU.}</p>
         */
        PARSEC( new BigDecimal( "3.0857E16" ), "pc", 2 );

            /*------------*\
        ====** Attributes **==============================================
            \*------------*/
        /**
         *  <p>{@summary The factor.}</p>
         */
        private final BigDecimal m_Factor;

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
         *  @param  factor  The factor.
         *  @param  unitSymbol    The unit symbol String.
         */
        private Unit( final BigDecimal factor, final String unitSymbol )
        {
            this( factor, unitSymbol, 0 );
        }   //  Unit()

        /**
         *  <p>{@summary {@constructor}}</p>>
         *
         *  @param  factor  The factor.
         *  @param  unitSymbol    The unit symbol String.
         *  @param  precision   The default precision.
         */
        private Unit( final BigDecimal factor, final String unitSymbol, final int precision )
        {
            m_Factor = factor.stripTrailingZeros();
            m_UnitSymbol = unitSymbol;
            m_Precision = precision;
        }   //  Unit()

            /*---------*\
        ====** Methods **=================================================
            \*---------*/
        /**
         *  {@inheritDoc}
         */
        @Override
        public final Unit baseUnit() { return METER; }

        /**
         *  {@inheritDoc}
         */
        @Override
        public final BigDecimal factor() { return m_Factor; }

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

            //---* Done *-------------------------------------------------
            return retValue;
        }   //  forUnit()

        /**
         *  {@inheritDoc}
         */
        @Override
        public final int getPrecision() { return m_Precision; }

        /**
         *  {@inheritDoc}
         */
        @Override
        public final String unitSymbol() { return m_UnitSymbol; }
    }
    //  enum Unit

        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>>
     *
     *  @param  dimension   The dimension.
     *  @param  value   The value.
     */
    public Length( final Unit dimension, final BigDecimal value )
    {
        //---* Daddy's performing the null check ... *--------------------
        //noinspection unchecked
        super( dimension, value, DEFAULT_VALIDATOR );
    }   //  Length()

    /**
     *  <p>{@summary {@constructor}}</p>>
     *
     *  @param  dimension   The dimension.
     *  @param  value   The value; it must be possible to parse the given
     *      String into a
     *      {@link BigDecimal}.
     *  @throws NumberFormatException   The provided value cannot be converted
     *      into a {@code BigDecimal}.
     */
    public Length( final Unit dimension, final String value ) throws NumberFormatException
    {
        //---* Daddy's performing the null check ... *--------------------
        //noinspection unchecked
        super( dimension, value, DEFAULT_VALIDATOR );
    }   //  Length()

    /**
     *  <p>{@summary {@constructor}}</p>>
     *
     *  @param  <N> The type of {@code value}.
     *  @param  dimension   The dimension.
     *  @param  value   The value.
     */
    public <N extends Number> Length( final Unit dimension, final N value )
    {
        //---* Daddy's performing the null check ... *--------------------
        //noinspection unchecked
        super( dimension, value, DEFAULT_VALIDATOR );
    }   //  Length()

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final Length clone()
    {
        @SuppressWarnings( "cast" )
        final var retValue = super.clone();

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  clone()
}
//  class Length