/*
 * ============================================================================
 * Copyright © 2002-2026 by Thomas Thrien.
 * All Rights Reserved.
 * ============================================================================
 * Licensed to the public under the agreements of the GNU Lesser General Public
 * License, version 3.0 (the "License"). You may obtain a copy of the License at
 *
 *      http://www.gnu.org/licenses/lgpl.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.tquadrat.foundation.value;

import static java.lang.Integer.signum;
import static java.util.FormattableFlags.LEFT_JUSTIFY;
import static java.util.Locale.ROOT;
import static java.util.regex.Pattern.compile;
import static org.apiguardian.api.API.Status.STABLE;
import static org.tquadrat.foundation.lang.Objects.isNull;
import static org.tquadrat.foundation.lang.Objects.requireNonNullArgument;
import static org.tquadrat.foundation.lang.Objects.requireNotBlankArgument;
import static org.tquadrat.foundation.util.StringUtils.Padding.PADDING_LEFT;
import static org.tquadrat.foundation.util.StringUtils.Padding.PADDING_RIGHT;
import static org.tquadrat.foundation.util.StringUtils.pad;

import java.io.Serial;
import java.io.Serializable;
import java.util.Formattable;
import java.util.Formatter;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.IntStream;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;

/**
 *  <p>{@summary An implementation for the German
 *  &quot;Krankenversichertennummer&quot; (KVNR).} Internally, the KVNR has 20
 *  or even 30 places, but the visible part that is printed on the
 *  &quot;Versichertenkarte&quot; that is covered by this class has just ten
 *  places (one uppercase letter and nine digits).</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: HexUtils.java 747 2020-12-01 12:40:38Z tquadrat $
 *  @since 0.25.17
 *
 *  @UMLGraph.link
 */
@SuppressWarnings( {"SerializableDeserializableClassInSecureContext", "NewClassNamingConvention"} )
@ClassVersion( sourceVersion = "$Id: HexUtils.java 747 2020-12-01 12:40:38Z tquadrat $" )
@API( status = STABLE, since = "0.25.17" )
public final class KVNR implements CharSequence, Comparable<KVNR>, Formattable, Serializable
{
        /*-----------*\
    ====** Constants **========================================================
        \*-----------*/
    /**
     *  <p>{@summary The regular expression that is used to verify the
     *  &quot;Krankenversichertennummer&quot;: {@value}.}</p>
     */
    public static final String KVNR_PATTERN = "[A-Z][0-9]{9}";

        /*------------*\
    ====** Attributes **=======================================================
        \*------------*/
    /**
     *  <p>{@summary The value.}</p>
     */
    private final String m_Value;

        /*------------------------*\
    ====** Static Initialisations **===========================================
        \*------------------------*/
    /**
     *  <p>{@summary The serial version UID for objects of this class:
     *  {@value}.}</p>
     *
     *  @hidden
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *  <p>{@summary The pattern that is used to verify the
     *  &quot;Krankenversichertennummer&quot;.}</p>
     */
    private static final Pattern m_KVNRPattern;

    static
    {
        try
        {
            m_KVNRPattern = compile( KVNR_PATTERN );
        }
        catch( final PatternSyntaxException e )
        {
            throw new ExceptionInInitializerError( e );
        }
    }

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *  <p>The constructor will accept both lowercase and uppercase letters as
     *  first character, while
     *  {@link #isValid(String)}
     *  rejects lowercase letters.</p>
     *  <p>In any case, the KVNR is stored with an uppercase letter a first
     *  character.</p>
     */
    public KVNR( final String kvnr )
    {
        m_Value = validate( kvnr );
    }   //  KVNR()

        /*---------*\
    ====** Methods **==========================================================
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
    public final int compareTo( final KVNR o )
    {
        final var retValue = signum( m_Value.compareTo( o.m_Value ) );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  compareTo()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final boolean equals( final Object o )
    {
        var retValue = (this == o );
        if( !retValue && o instanceof KVNR other )
        {
            retValue = m_Value.equals( other.m_Value );
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  equals()

    /**
     *  <p>{@summary Returns the &quot;Krankenversichertennummer&quot; in a
     *  &quot;pretty-printed&quot; style.}</p>
     *
     *  @return The &quot;pretty-printed&quot;
     *      &quot;Krankenversichertennummer&quot;.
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
     *  <p>{@summary Performs the validation for the given KVNR.}</p>
     *
     *  @param  kvnr    The &quot;Krankenversichertennummer&quot; to be
     *      validated.
     *  @return {@true} if the given &quot;Krankenversichertennummer&quot; is
     *      valid, otherwise {@false}.
     */
    public static final boolean isValid( final String kvnr )
    {
        final boolean retValue = verify( requireNotBlankArgument( kvnr, "kvnr" ) ).isEmpty();

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  isValid()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final int length() { return m_Value.length(); }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final CharSequence subSequence( final int start, final int end )
    {
        final var retValue = m_Value.subSequence( start, end );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  subSequence()

    /**
     *  {@inheritDoc}
     */
    @Override
    public final String toString() { return m_Value; }

    /**
     *  <p>{@summary Performs the validation for the given
     *  &quot;Krankenversichertennummer&quot;.}</p>
     *
     *  @param  kvnr    The &quot;Krankenversichertennummer&quot; to be
     *      validated.
     *  @return The given &quot;Krankenversichertennummer&quot; if it is valid.
     *  @throws IllegalArgumentException    The given person id is invalid.
     */
    private static final String validate( final String kvnr ) throws IllegalArgumentException
    {
        final var retValue = requireNotBlankArgument( kvnr, "kvnr" ).toUpperCase( ROOT );
        verify( retValue ).ifPresent( msg -> { throw new IllegalArgumentException( msg ); } );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  validate()

    /**
     *  <p>{@summary Verifies the given
     *  &quot;Krankenversichertennummer&quot;.}</p>
     *
     *  @param  kvnr    The KVNR to verify.
     *  @return An instance of
     *      {@link Optional}
     *      that holds the error message – if any. An
     *      {@linkplain Optional#empty() emtpy}
     *      return value indicates a valid KVNR.
     */
    private static final Optional<String> verify( final String kvnr )
    {
        String message = null;

        final var firstLetter = kvnr.charAt( 0 );
        if( firstLetter < 'A' || firstLetter > 'Z' )
        {
            message = """
                First letter of a KVNR must be a capital letter between 'A' and 'Z': %s\
                """.formatted( kvnr );
        }
        if( isNull( message ) && kvnr.length() != 10 )
        {
            message = """
                Length of KVNR must be 10; it is %2$d: %1$s\
                """.formatted( kvnr, kvnr.length() );
        }
        if( isNull( message ) && !m_KVNRPattern.matcher( kvnr ).matches() )
        {
            message = """
                Invalid format for KVNR: %s\
                """.formatted( kvnr );
        }

        if( isNull( message ) )
        {
            //---* Calculate the check digit *---------------------------------
            final var digits = "%02d".formatted( firstLetter - 'A' + 1 ).concat( kvnr.substring( 1, 9 ) );

            /*
             * Calculate weighted sums of digits
             * Weighting: 1, 2, 1, 2, 1, 2, 1, 2, 1, 2
             */
            var sum = 0;
            for( var index = 0; index < digits.length(); ++index )
            {
                final var digit = Character.getNumericValue( digits.charAt( index ) );
                final var factor = (index % 2 == 0) ? 1 : 2;
                final var product = digit * factor;

                /*
                 * Add the digital root of the product
                 * For values >= 10, this is product - 9.
                 */
                sum += (product >= 10) ? (product - 9) : product;
            }

            //---* Modulo 10 yields the check digit directly *-----------------
            final var checkDigit = sum % 10;
            final var lastDigit = Character.getNumericValue( kvnr.charAt( 9 ) );
            if( checkDigit != lastDigit )
            {
                message = """
                    The check digit is invalid! It is %3$d, but %2$d was expected: %1$s\
                    """.formatted( kvnr, lastDigit, checkDigit );
            }
        }

        final var retValue = Optional.ofNullable( message );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  verify()
}
//  class KVNR

/*
 *  End of File
 */