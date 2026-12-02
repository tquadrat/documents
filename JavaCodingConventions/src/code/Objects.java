import static java.lang.Integer.signum;
import static java.util.Arrays.deepToString;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.DoublePredicate;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 *  <p>{@summary This class consists of several utility methods working on
 *  {@link Object}
 *  instances, similar to those on
 *  {@link Arrays}
 *  or
 *  {@link Collections}.}</p>
 *  <p>The class was originally inspired by the class of the same name
 *  that was finally introduced with the Java&nbsp;7 release; some of its
 *  methods will delegate to
 *  {@link java.util.Objects java.util.Objects},
 *  others will extend the functionality of the methods with the same name
 *  from {@code java.util.Objects}.</p>
 *  <p>If a method from {@code java.util.Objects} would throw a
 *  {@link NullPointerException},
 *  the method with the same name from this class would throw a
 *  {@link IllegalArgumentException}
 *  instead.</p>
 */
@UtilityClass
public final class Objects
{
        /*--------------*\
    ====** Constructors **================================================
        \*--------------*/
    /**
     *  <p>{@summary {@noInstance}</p>}
     */
    private Objects() { throw new PrivateConstructorForStaticClassCalledError( Objects.class ); }

        /*---------*\
    ====** Methods **=====================================================
        \*---------*/
    /**
     *  <p>{@summary Checks if the sub-range from {@code fromIndex} 
     *  (inclusive) to {@code fromIndex + size} (exclusive) is within the
     *  bounds of range from {@code 0} (inclusive) to {@code length}
     *  (exclusive).}</p>
     *  <p>The sub-range is defined to be out-of-bounds if any of the
     *  following inequalities is true:</p>
     *  <ul>
     *    <li>{@code fromIndex < 0}</li>
     *    <li>{@code size < 0}</li>
     *    <li>{@code fromIndex + size > length}, taking into account integer
     *    overflow</li>
     *    <li>{@code length < 0}, which is implied from the former
     *    inequalities</li>
     *  </ul>
     *
     *  @param  fromIndex   The lower-bound (inclusive) of the sub-interval.
     *  @param  size    The size of the sub-range.
     *  @param  length  The upper-bound (exclusive) of the range.
     *  @return The {@code fromIndex} if the sub-range is within bounds of
     *      the range.
     *  @throws IllegalArgumentException    The sub-range is 
     *      out-of-bounds.
     */
    public static final int checkFromIndexSize( final int fromIndex, final int size, final int length )
    {
        if( (long) fromIndex + (long) size > Integer.MAX_VALUE ) throw new IllegalArgumentException( """
````````````Upperbound of subrange [%d,%d[ is too large\
````````````""".formatted( fromIndex, (long) fromIndex + (long) size ) );

        final var retValue = checkFromToIndex( fromIndex, fromIndex + size, length );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  checkFromIndexSize()

    /**
     *  <p>{@summary Checks if the sub-range from {@code fromIndex}
     *  (inclusive) to {@code toIndex} (exclusive) is within the bounds
     *  of range from {@code 0} (inclusive) to {@code length}
     *  (exclusive).}</p>
     *  <p>The sub-range is defined to be out-of-bounds if any of the
     *  following inequalities is true:</p>
     *  <ul>
     *    <li>{@code fromIndex < 0}</li>
     *    <li>{@code fromIndex > toIndex}</li>
     *    <li>{@code toIndex > length}</li>
     *    <li>{@code length < 0}, which is implied from the former
     *    inequalities</li>
     *  </ul>
     *
     *  @param  fromIndex   The lower-bound (inclusive) of the sub-range.
     *  @param  toIndex The upper-bound (exclusive) of the sub-range.
     *  @param  length  The upper-bound (exclusive) the range.
     *  @return The {@code fromIndex} if the sub-range is within bounds of
     *      the range.
     *  @throws IllegalArgumentException    The sub-range is
     *      out-of-bounds.
     */
    public static final int checkFromToIndex( final int fromIndex, final int toIndex, final int length )
    {
        if( fromIndex < 0 ) throw new IllegalArgumentException( "fromIndex %d is less than 0".formatted( fromIndex ) );
        if( toIndex < 0 ) throw new IllegalArgumentException( "toIndex %d is less than 0".formatted( toIndex ) );
        if( fromIndex > toIndex ) throw new IllegalArgumentException( "fromIndex %d is greater than toIndex %d".formatted( fromIndex, toIndex ) );
        if( length < 0 ) throw new IllegalArgumentException( "length %d is less than 0".formatted( length ) );
        if( (fromIndex > length) || (toIndex > length) ) throw new IllegalArgumentException( """
````````````Subrange [%d,%d[ is out of bounds for range [0,%d[\
````````````""".formatted( fromIndex, toIndex, length ) );

        //---* Done *-----------------------------------------------------
        return fromIndex;
    }   //  checkFromToIndex()

    /**
     *  <p>{@summary Checks if the {@code index} is within the bounds of
     *  the range from {@code 0} (inclusive) to {@code length}
     *  (exclusive).}</p>
     *  <p>The {@code index} is defined to be out-of-bounds if any of the
     *  following inequalities is true:</p>
     *  <ul>
     *    <li>{@code index < 0}</li>
     *    <li>{@code index >= to}</li>
     *    <li>{@code to < 0}, which is implied from the former
     *    inequalities</li>
     *  </ul>
     *
     *  @param  index   The index.
     *  @param  length  The upper-bound (exclusive) of the range.
     *  @return The {@code index} if it is within bounds of the range.
     *  @throws IllegalArgumentException    The {@code index} is
     *      out-of-bounds.
     */
    public static final int checkIndex( final int index, final int length )
    {
        if( index < 0 ) throw new IllegalArgumentException( "index %d is less than 0".formatted( index ) );
        if( length < 0 ) throw new IllegalArgumentException( "length %d is less than 0".formatted( length ) );

        final var retValue = checkRange( index, 0, length );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  checkIndex()

    /**
     *  <p>{@summary Checks if the {@code value} is within the bounds of
     *  the range from {@code from} (inclusive) to {@code to}
     *  (exclusive).}</p>
     *  <p>The {@code value} is defined to be out-of-bounds if any of the
     *  following inequalities is true:</p>
     *  <ul>
     *    <li>{@code from > to}</li>
     *    <li>{@code value < from}</li>
     *    <li>{@code value >= to}</li>
     *  </ul>
     *
     *  @param  value   The value.
     *  @param  from    The lower-bound (inclusive) of the range.
     *  @param  to  The upper-bound (exclusive) of the range.
     *  @return The {@code value} if it is within bounds of the range.
     *  @throws IllegalArgumentException    The {@code value} is
     *      out-of-bounds.
     */
    public static final int checkRange( final long value, final long from, final long to )
    {
        if( from > to ) throw new IllegalArgumentException( "from %d is greater than to %d".formatted( from, to ) );
        if( (value < from) || (value >= to) ) throw new IllegalArgumentException( """
````````````The value %d is not within range [%d,%d[\
````````````""".formatted( value, from, to ) );

        //---* Done *-----------------------------------------------------
        return value;
    }   //  checkRange()

    /**
     *  <p>{@summary Checks if the {@code value} is within the bounds of
     *  the range from {@code from} (inclusive) to {@code to}
     *  (exclusive).}</p>
     *  <p>The {@code value} is defined to be out-of-bounds if any of the
     *  following inequalities is true:</p>
     *  <ul>
     *    <li>{@code from > to}</li>
     *    <li>{@code value < from}</li>
     *    <li>{@code value >= to}</li>
     *  </ul>
     *
     *  @param  value   The value.
     *  @param  from    The lower-bound (inclusive) of the range.
     *  @param  to  The upper-bound (exclusive) of the range.
     *  @return The {@code value} if it is within bounds of the range.
     *  @throws IllegalArgumentException    The {@code value} is
     *      out-of-bounds.
     */
    public static final double checkRange( final double value, final double from, final double to )
    {
        if( from > to ) throw new IllegalArgumentException( "from %f is greater than to %f".formatted( from, to ) );
        if( (value < from) || (value >= to) ) throw new IllegalArgumentException( """
````````````The value %f is not within range [%f,%f[\
````````````""".formatted( value, from, to ) );

        //---* Done *-----------------------------------------------------
        return value;
    }   //  checkRange()

    /**
     *  <p>{@summary Throws the exception provided by the given supplier
     *  if the condition resolves to {@false}.}</p>
     *  <p>Basically, this method is a replacement for the code sequence
     *  below:</p>
     *  <div class="source-container"><pre>…
     *  if( !&lt;<i>condition</i>&gt; )
     *  {
     *      throw new &lt;<i>WhatEver</i>&gt;Exception( &lt;<i>WhatEverMessage</i>&gt; );
     *  }
     *  …</pre></div>
     *  <p>Code using this method may be easier to read than the
     *  {@code if} statement above:</p>
     *  <div class="source-container"><pre>…
     *  checkState( &lt;<i>condition</i>&gt;, () -> new &lt;<i>WhatEver</i>&gt;Exception( &lt;<i>WhatEverMessage</i>&gt; ) );
     *  …</pre></div>
     *
     *  @param  <E> The type of the exception that is thrown in case the
     *      condition is not met.
     *  @param  condition   The condition to check.
     *  @param  exception   The exception to throw.
     *  @throws E   The condition was not met.
     */
    public static final <E extends Exception> void checkState( final boolean condition, final Supplier<E> exception ) throws E
    {
        requireNonNullArgument( exception, "exception" );
        if( !condition ) throw exception.get();
    }   //  checkState()

    /**
     *  <p>{@summary Returns 0 if the arguments are identical and
     *  {@code comparator.compare(a, b)} otherwise.}</p>
     *  <p>Consequently, if both arguments are {@null}, 0 is returned.</p>
     *
     *  @param  <T> The type of the objects being compared.
     *  @param  object  An object.
     *  @param  other   Another object to be compared with the first
     *      object.
     *  @param  comparator  The
     *      {@link Comparator}
     *      to compare the first two arguments.
     *  @return 0 if the arguments are identical and +1, 0, or -1, based
     *      on the return value of {@code c.compare(a, b)} otherwise.
     *  @throws NullArgumentException   The {@code comparator} is {@null}.
     *
     *  @see Comparable
     *  @see Comparator
     */
    public static final <T> int compare( final T object, final T other, final Comparator<? super T> comparator ) throws NullArgumentException
    {
        final var retValue = object == other ? 0 : signum( java.util.Objects.compare( object, other, requireNonNullArgument( comparator, "comparator" ) ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  compare()

    /**
     *  <p>{@summary Returns {@true} if the arguments are deeply equal to
     *  each other and {@false} otherwise.}</p>
     *  <p>Two {@null} values are deeply equal. If both arguments are
     *  arrays, the algorithm in
     *  {@link Arrays#deepEquals(Object[], Object[]) Arrays.deepEquals()}
     *  is used to determine equality. Otherwise, equality is determined
     *  by using the
     *  {@link Object#equals(Object) equals()}
     *  method of the first argument.</p>
     *
     *  @param  object  An object.
     *  @param  other   Another object to be compared with the first
     *      object for deep equality.
     *  @return {@true} if the arguments are deeply equal to each other
     *      and {@false} otherwise.
     *
     *  @see    Arrays#deepEquals(Object[],Object[])
     *  @see    Objects#equals(Object,Object)
     */
    public static final boolean deepEquals( final Object object, final Object other ) { return java.util.Objects.deepEquals( object, other ); }

    /**
     *  <p>{@summary Returns {@true} if the arguments are equal to each
     *  other and {@false} otherwise.}</p>
     *  <p> Consequently, if both arguments are {@null}, {@true} is
     *  returned and if exactly one argument is {@null}, {@false} is
     *  returned.  Otherwise, equality is determined by using the
     *  {@link Object#equals(Object) equals()}
     *  method of the first argument.</p>
     *  <p>Calls
     *  {@link java.util.Objects#equals(Object, Object)}
     *  internally.</p>
     *
     *  @param  object  An object.
     *  @param  other   Another object to be compared with the first one
     *      for equality.
     *  @return {@true} if the arguments are equal to each other and
     *      {@false} otherwise.
     *
     *  @see    Object#equals(Object)
     */
    public static final boolean equals( final Object object, final Object other ) { return java.util.Objects.equals( object, other ); }

    /**
     *  <p>{@summary Generates a hash code for a sequence of input
     *  values.} The hash code is generated as if all the input values
     *  were placed into an array, and that array is hashed by calling
     *  {@link Arrays#hashCode(Object[])}.</p>
     *
     *  @param  values  The values to be hashed.
     *  @return A hash value of the sequence of input values.
     *
     *  @see    List#hashCode
     */
    public static final int hash( final Object... values ) { return Arrays.hashCode( values ); }

    /**
     *  <p>{@summary Returns the hash code of a non-{@null} argument and 0
     *  for a {@null} argument.}</p>
     *
     *  @param o   An object.
     *  @return The hash code of an argument that is not {@null}, and 0
     *      for a {@null} argument,
     *
     *  @see    Object#hashCode
     */
    public static final int hashCode( final Object o ) { return java.util.Objects.hashCode( o ); }

    /**
     *  <p>{@summary Returns {@true} if the provided reference is
     *  {@null}, otherwise returns {@false}.}</p>
     *  <p>This method can be used as a
     *  {@link java.util.function.Predicate},
     *  {@code filter(Objects::isNull)}.</p>
     *  <p>Calls
     *  {@link java.util.Objects#isNull(Object) java.util.Objects.isNull()}
     *  internally.</p>
     *
     *  @param  obj A reference to be checked against {@null}.
     *  @return {@true} if the provided reference is {@null},
     *      otherwise {@false}
     *
     *  @see    java.util.function.Predicate
     */
    public static final boolean isNull( final Object obj ) { return java.util.Objects.isNull( obj ); }

    /**
     *  <p>{@summary Provides a replacement value if the given string
     *  value is {@null} or empty.}</p>
     *
     *  @param  <T> The type of the object to map.
     *  @param  value   The object to map; can be {@null} (obviously).
     *  @param  supplier    The supplier for the replacement function.
     *  @return The provided object if that is not {@null} and not empty,
     *      or the result from the supplier method. Keep in mind that this
     *      result can be {@null} or empty!
     */
    public static final <T extends CharSequence> T mapFromEmpty( final T value, final Supplier<? extends T> supplier )
    {
        requireNonNullArgument( supplier, "supplier" );
        final var retValue = isNull( value ) || value.isEmpty()
            ? supplier.get()
            : value;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  mapFromEmpty()

    /**
     *  <p>{@summary Provides a replacement value if the given string
     *  value is {@null} or empty.}</p>
     *
     *  @param  <T> The type of the object to map.
     *  @param  value   The object to map; can be {@null} (obviously).
     *  @param  replacement  The replacement value; it may not be {@null}
     *      or empty.
     *  @return The provided object if that is not {@null}, or the
     *      replacement value.
     */
    public static final <T extends CharSequence> T mapFromEmpty( final T value, final T replacement )
    {
        requireNotEmptyArgument( replacement, "replacement" );
        final var retValue = isNull( value )
             ? replacement
             : value;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  mapFromEmpty()

    /**
     *  <p>{@summary Provides a replacement value if the given value is
     *  {@null}.}</p>
     *
     *  @param  <T> The type of the object to map.
     *  @param  value   The object to map; can be {@null} (obviously).
     *  @param  supplier    The supplier for the replacement function.
     *  @return The provided object if that is not {@null}, or the result
     *      from the supplier method. Keep in mind that this result can be
     *      {@null}!
     */
    public static final <T> T mapFromNull( final T value, final Supplier<? extends T> supplier )
    {
        requireNonNullArgument( supplier, "supplier" );
        final var retValue = isNull( value )
            ? supplier.get()
            : value;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  mapFromNull()

    /**
     *  <p>{@summary Provides a replacement value if the given value is
     *  {@null}.}</p>
     *
     *  @param  <T> The type of the object to map.
     *  @param  value   The object to map; can be {@null}.
     *  @param  replacement  The replacement value; it may not be {@null}.
     *  @return The provided object if that is not {@null}, or the
     *      replacement value.
     */
    public static final <T> T mapFromNull( final T value, final T replacement )
    {
        requireNonNullArgument( replacement, "replacement" );
        final var retValue = isNull( value )
                             ? replacement
                             : value;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  mapFromNull()

    /**
     *  <p>{@summary Maps (converts) the given object instance by applying
     *  the provided mapper if the instance is not {@null}.}</p>
     *  <p>The mapper function will not be called at all if the given
     *  instance is {@null}.</p>
     *
     *  @param  <T> The type of the object to map.
     *  @param  <R> The type of the result.
     *  @param  o   The object to map; can be {@null}.
     *  @param  mapper  The mapping function.
     *  @return The result of the mapping, or {@null} if the given object
     *      instance was already {@null}. Keep in mind that the result of
     *      the mapping can be {@null}!
     */
    public static final <T,R> R mapNonNull( final T o, final Function<T,? extends R> mapper )
    {
        final R retValue = nonNull( o ) ? requireNonNullArgument( mapper, "mapper" ).apply( o ) : null;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  mapNonNull()

    /**
     *  <p>{@summary Maps (converts) the given object instance by applying
     *  the provided mapper if the instance is not {@null} or returns the
     *  given default value.}</p>
     *  <p>The mapper function will not be called at all if the given
     *  instance is {@null}.</p>
     *
     *  @param  <T> The type of the object to map.
     *  @param  <R> The type of the result.
     *  @param  o   The object to map; can be {@null}.
     *  @param  mapper  The mapping function.
     *  @param  defaultValue    The default value; can be {@null}.
     *  @return The result of the mapping, or the default value if the
     *      given object instance is {@null}. Keep in mind that the result
     *      of the mapping can be {@null}!
     */
    public static final <T,R> R mapNonNull( final T o, final Function<T,? extends R> mapper, final R defaultValue )
    {
        final R retValue = nonNull( o ) ? requireNonNullArgument( mapper, "mapper" ).apply( o ) : defaultValue;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  mapNonNull()

    /**
     *  <p>{@summary Returns {@true} if the provided reference is not
     *  {@null}, otherwise returns {@false}.}</p>
     *  <p>This method exists to be used as a
     *  {@link java.util.function.Predicate},
     *  {@code filter(Objects::nonNull)}</p>
     *
     *  @param  obj A reference to be checked against {@null}
     *  @return {@false} if the provided reference is {@null},
     *      otherwise {@true}
     *
     *  @see java.util.function.Predicate
     */
    public static final boolean nonNull( final Object obj ) { return java.util.Objects.nonNull( obj ); }

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, an
     *  {@link IllegalArgumentException}
     *  is thrown.}</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  obj The value to check; can be {@null}.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code obj} failed the
     *      validation.
     */
    public static final <T> T require( final T obj, final Predicate<? super T> validation ) throws IllegalArgumentException
    {
        if( !requireNonNullArgument( validation, "validation" ).test( obj ) )
        {
            throw new IllegalArgumentException();
        }

        //---* Done *-----------------------------------------------------
        return obj;
    }   //  require()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, an
     *  {@link IllegalArgumentException}
     *  with the specified message is thrown.}</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  obj The value to check; can be {@null}.
     *  @param  message The message that is set to the thrown exception.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code obj} failed the
     *      validation.
     *  @throws NullArgumentException   {@code message} is {@null}.
     *  @throws EmptyArgumentException  {@code message} is the empty
     *      String.
     */
    public static final <T> T require( final T obj, final String message, final Predicate<? super T> validation ) throws IllegalArgumentException, NullArgumentException, EmptyArgumentException
    {
        requireNotEmptyArgument( message, "message" );

        if( !requireNonNullArgument( validation, "validation" ).test( obj ) )
        {
            throw new IllegalArgumentException( message );
        }

        //---* Done *-----------------------------------------------------
        return obj;
    }   //  require()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, a customized
     *  {@link IllegalArgumentException}
     *  is thrown.}</p>
     *  <p>Unlike the method
     *  {@link #require(Object,String,Predicate)},
     *  this method allows to defer the creation of the message until
     *  after the validation was performed (and failed). While this may
     *  confer a performance advantage in the success case, some care
     *  should be taken that the costs for the creation of the message
     *  supplier are less than the cost of just creating the String
     *  message directly.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  obj The value to check; can be {@null}.
     *  @param  messageSupplier The supplier of the detail message to be
     *      used in the event that {@code IllegalArgumentException} is
     *      thrown. If {@null} or if it returns {@null}, no detail message
     *      is provided to the exception.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws NullArgumentException   The validation is {@null}.
     *  @throws IllegalArgumentException {@code obk} failed the
     *      validation.
     */
    public static final <T> T require( final T obj, final Supplier<String> messageSupplier, final Predicate<? super T> validation ) throws IllegalArgumentException
    {
        if( !requireNonNullArgument( validation, "validation" ).test( obj ) )
        {
            final var exception = nonNull( messageSupplier )
                ? new IllegalArgumentException( messageSupplier.get() )
                : new IllegalArgumentException();
            throw exception;
        }

        //---* Done *-----------------------------------------------------
        return obj;
    }   //  require()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, a customized
     *  {@link IllegalArgumentException}
     *  is thrown.}</p>
     *  <p>Unlike the method
     *  {@link #require(Object,String,Predicate)},
     *  this method allows to defer the creation of the message until
     *  after the validation was performed (and failed). While this may
     *  confer a performance advantage in the success case, some care
     *  should be taken that the costs the creation of the message
     *  supplier are less than the cost of just creating the String
     *  message directly.</p>
     *  <p>This implementation is different from
     *  {@link #requireNonNull(Object,Supplier)}
     *  as it takes an instance of
     *  {@link Function}
     *  for the {@code messageSupplier}. That function is called with
     *  {@code obj} as the argument; this allows to add the invalid value
     *  to the exception detail message. The provided message supplier
     *  function must accept {@null} as a valid argument.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  obj The value to check; can be {@null}.
     *  @param  messageSupplier The supplier of the detail message to be
     *      used in the event that a {@code IllegalArgumentException} is
     *      thrown. If {@null} or if it returns {@null}, no detail message
     *      is provided.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws NullArgumentException   The validation is {@null}.
     *  @throws IllegalArgumentException {@code obj} failed the
     *      validation.
     */
    public static final <T> T require( final T obj, final Function<? super T,String> messageSupplier, final Predicate<? super T> validation ) throws IllegalArgumentException
    {
        requireNonNullArgument( messageSupplier, "messageSupplier" );
        if( !requireNonNullArgument( validation, "validation" ).test( obj ) )
        {
            throw new IllegalArgumentException( messageSupplier.apply( obj ) );
        }

        //---* Done *-----------------------------------------------------
        return obj;
    }   //  require()

    /**
     *  <p>{@summary Checks if the argument is within the bounds of the
     *  range from {@code from} (inclusive) to {@code to} (exclusive).}</p>
     *  <p>The argument is defined to be out-of-bounds if any of the
     *  following inequalities is true:</p>
     *  <ul>
     *    <li>{@code from > to}</li>
     *    <li>{@code argument < from}</li>
     *    <li>{@code argument >= to}</li>
     *  </ul>
     *
     *  @param  arg The argument value.
     *  @param  name    The parameter name.
     *  @param  from    The lower-bound (inclusive) of the range.
     *  @param  to  The upper-bound (exclusive) of the range.
     *  @return The argument if it is within bounds of the range.
     *  @throws IllegalArgumentException    The {@code value} is out-of-bounds.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    public static final long requireInRangeArgument( final long arg, final String name, final long from, final long to )
    {
        requireNotBlankArgument( name, "name" );
        
        if( from > to ) throw new IllegalArgumentException( "from %d is greater than to %d".formatted( from, to ) );
        if( (arg < from) || (arg >= to) ) throw new IllegalArgumentException( """
````````````The value %2$d for "%1$s"is not within range [%3$d,%4$d[\
````````````""".formatted( name, arg, from, to ) );

        //---* Done *----------------------------------------------------------
        return arg;
    }   //  requireInRangeArgument()

    /**
     *  <p>{@summary Checks if the argument is within the bounds of the
     *  range from {@code from} (inclusive) to {@code to} (exclusive).}</p>
     *  <p>The argument is defined to be out-of-bounds if any of the
     *  following inequalities is true:</p>
     *  <ul>
     *    <li>{@code from > to}</li>
     *    <li>{@code argument < from}</li>
     *    <li>{@code argument >= to}</li>
     *  </ul>
     *
     *  @param  arg The argument value.
     *  @param  name    The parameter name.
     *  @param  from    The lower-bound (inclusive) of the range.
     *  @param  to  The upper-bound (exclusive) of the range.
     *  @return The argument if it is within bounds of the range.
     *  @throws IllegalArgumentException    The {@code value} is out-of-bounds.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    public static final double requireInRangeArgument( final double arg, final String name, final double from, final double to )
    {
        requireNotBlankArgument( name, "name" );
        
        if( from > to ) throw new IllegalArgumentException( "from %f is greater than to %f".formatted( from, to ) );
        if( (arg < from) || (arg >= to) ) throw new IllegalArgumentException( """
````````````The value %2$f for "%1$s"is not within range [%3$f,%4$f[\
````````````""".formatted( name, arg, from, to ) );

        //---* Done *----------------------------------------------------------
        return arg;
    }   //  requireInRangeArgument()

    /**
     *  <p>{@summary Checks if the given value {@code obj} is {@null} and
     *  throws a
     *  {@link NullArgumentException}
     *  if it is {@null}.}</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  obj The value to check.
     *  @return The value if it is not {@null}.
     *  @throws NullArgumentException   {@code obj} is {@null}.
     */
    public static final <T> T requireNonNull( final T obj ) throws NullArgumentException
    {
        if( isNull( obj ) ) throw new NullArgumentException();

        //---* Done *----------------------------------------------------------
        return obj;
    }   //  requireNonNull()

    /**
     *  <p>{@summary Checks if the given value {@code obj} is {@null} and
     *  throws a
     *  {@link IllegalArgumentException}
     *  with the specified message if it is {@null}.}</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  obj The value to check.
     *  @param  message The message that is set to the thrown exception.
     *  @return The value if it is not {@null}.
     *  @throws NullArgumentException   {@code message} or {@code obj} is
     *      {@null}.
     *  @throws EmptyArgumentException  {@code message} is the empty
     *      String.
     */
    public static final <T> T requireNonNull( final T obj, final String message ) throws IllegalArgumentException, NullArgumentException, EmptyArgumentException
    {
        requireNotEmptyArgument( message, "message" );
        if( isNull( obj ) ) throw new IllegalArgumentException( message );

        //---* Done *-----------------------------------------------------
        return obj;
    }   //  requireNonNull()

    /**
     *  <p>{@summary Checks that the specified object reference is not
     *  {@null} and throws a customized
     *  {@link IllegalArgumentException}
     *  if it is.}</p>
     *  <p>Unlike the method
     *  {@link #requireNonNull(Object,String)},
     *  this method allows to defer the creation of the message until
     *  after the null check failed. While this may confer a performance
     *  advantage in the non-{@null} case, when deciding to call this
     *  method care should be taken that the costs of creating the message
     *  supplier are less than the cost of just creating the String
     *  message.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  obj The value to check.
     *  @param  messageSupplier The supplier of the detail message to be
     *      used in the event that a {@code IllegalArgumentException} is
     *      thrown. If {@null}, no detail message is provided.
     *  @return The value if it is not {@null}.
     *  @throws IllegalArgumentException    {@code obj} is {@null}
     */
    public static final <T> T requireNonNull( final T obj, final Supplier<String> messageSupplier) throws IllegalArgumentException
    {
        if( isNull( obj ) )
        {
            final var message = isNull( messageSupplier ) ? messageSupplier.get() : null;
            throw new IllegalArgumentException( message );
        }

        //---* Done *-----------------------------------------------------
        return obj;
    }   //  requireNonNull()

    /**
     *  <p>{@summary Checks if the given argument {@code a} is {@null} and
     *  throws a
     *  {@link NullArgumentException}
     *  if it is {@null}.}</p>
     *
     *  @param  <T> The type of the argument to check.
     *  @param  arg The argument to check.
     *  @param  name    The name of the parameter; this is used for the
     *      error message.
     *  @return The argument if it is not {@null}.
     *  @throws NullArgumentException   {@code arg} is {@null}.
     */
    public static final <T> T requireNonNullArgument( final T arg, final String name )
    {
        if( isNull( name ) ) throw new NullArgumentException( "name" );
        if( name.isEmpty() ) throw new EmptyArgumentException( "name" );
        if( name.isBlank() ) throw new BlankArgumentException( "name" );
        if( isNull( arg ) ) throw new NullArgumentException( name );

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireNonNullArgument()

    /**
     *  <p>{@summary Checks if not both of the given arguments {@code arg}
     *  and {@code otherArg} are {@null} and throws a
     *  {@link NullArgumentException}
     *  if both are {@null}.} Otherwise, it returns {@code arg}.</p>
     *
     *  @param  <T> The type of the first argument to check.
     *  @param  arg The first argument to check; it will be returned in
     *      case of success, even if {@null}.
     *  @param  otherArg    The other argument to check.
     *  @param  name    The name of the first parameter; this is used for
     *      the error message.
     *  @param  otherName   The name of the other parameter; this is used
     *      for the error message.
     *  @return The first argument, even that might be {@null}.
     *  @throws NullArgumentException   Both arguments are {@null}.
     */
    public static final <T> T requireNonNullArgument( final T arg, final Object otherArg, final String name, final String otherName )
    {
        if( isNull( name ) ) throw new NullArgumentException( "name" );
        if( name.isEmpty() ) throw new EmptyArgumentException( "name" );
        if( name.isBlank() ) throw new BlankArgumentException( "name" );
        if( isNull( otherName ) ) throw new NullArgumentException( "otherName" );
        if( otherName.isEmpty() ) throw new EmptyArgumentException( "otherName" );
        if( otherName.isBlank() ) throw new BlankArgumentException( "otherName" );
        if( isNull( arg ) && isNull( otherArg ) )
        {
            throw new NullArgumentException( name, otherName );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireNonNullArgument()

    /**
     *  <p>{@summary Checks if the given String argument {@code arg} is
     *  {@null}, empty or blank and throws a
     *  {@link NullArgumentException}
     *  if it is {@null}, an
     *  {@link EmptyArgumentException}
     *  if it is empty, or a
     *  {@link BlankArgumentException}
     *  if it is blank.}</p>
     *
     *  @param  <T> The type of the argument to check.
     *  @param  arg The argument to check; may be {@null}.
     *  @param  name    The name of the parameter; this is used for the
     *      error message.
     *  @return The argument if it is not {@null}, empty or blank.
     *  @throws NullArgumentException   {@code arg} is {@null}.
     *  @throws EmptyArgumentException   {@code arg} is empty.
     *  @throws BlankArgumentException   {@code arg} is blank.
     *
     *  @see    String#isBlank()
     */
    public static final <T extends CharSequence> T requireNotBlankArgument( final T arg, final String name )
    {
        if( isNull( name ) ) throw new NullArgumentException( "name" );
        if( name.isEmpty() ) throw new EmptyArgumentException( "name" );
        if( name.isBlank() ) throw new BlankArgumentException( "name" );

        switch( arg )
        {
            case null -> throw new NullArgumentException( name );
            case final String string ->
            {
                if( string.isEmpty() ) throw new EmptyArgumentException( name );
                if( string.isBlank() ) throw new BlankArgumentException( name );
            }
            case final CharSequence charSequence ->
            {
                if( charSequence.isEmpty() ) throw new EmptyArgumentException( name );
                if( charSequence.toString().isBlank() ) throw new BlankArgumentException( name );
            }
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireNotBlankArgument()

    /**
     *  <p>{@summary Checks if the given argument {@code arg} is {@null}
     *  or empty and throws a
     *  {@link NullArgumentException}
     *  if it is {@null}, or an
     *  {@link EmptyArgumentException}
     *  if it is empty.}</p>
     *  <p>Strings, arrays, instances of
     *  {@link java.util.Collection} and
     *  {@link java.util.Map}
     *  as well as instances of
     *  {@link java.lang.StringBuilder},
     *  {@link java.lang.StringBuffer},
     *  and
     *  {@link java.lang.CharSequence}
     *  will be checked on being empty.</p>
     *  <p>For an instance of
     *  {@link java.util.Optional},
     *  the presence of a value is checked in order to determine whether
     *  the
     *  {@link Optional} is empty or not.</p>
     *  <p>Because the interface
     *  {@link java.util.Enumeration}
     *  does not provide an API for the check on emptiness
     *  ({@link java.util.Enumeration#hasMoreElements() hasMoreElements()}
     *  will return {@false} after all elements have been taken from
     *  the {@code Enumeration} instance), the result for arguments of
     *  this type has to be taken with caution.</p>
     *  <p>For instances of
     *  {@link java.util.stream.Stream},
     *  this method will only check for {@null} (like
     *  {@link #requireNonNullArgument(Object,String)}).
     *  This is because any operation on the stream itself would render it
     *  unusable for later processing.</p>
     *  <p>In case the argument is of type
     *  {@link Optional},
     *  this method behaves different from
     *  {@link #requireNotEmptyArgument(Optional,String)};
     *  this one will return the {@code Optional} instance, while the
     *  other method will return the contents of the {@code Optional}.</p>
     *  <p>This method will not work properly for instances of
     *  {@link java.util.StringJoiner}, because its method
     *  {@link java.util.StringJoiner#length() length()}
     *  will not return 0 when a prefix, suffix, or an
     *  &quot;{@linkplain java.util.StringJoiner#setEmptyValue(CharSequence) empty value}&quot;
     *  was provided.</p>
     *
     *  @param  <T> The type of the argument to check.
     *  @param  arg The argument to check; may be {@null}.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @return The argument if it is not {@null} or empty.
     *  @throws NullArgumentException   {@code arg} is {@null}.
     *  @throws EmptyArgumentException   {@code arg} is empty.
     */
    public static final <T> T requireNotEmptyArgument( final T arg, final String name )
    {
        if( isNull( name ) ) throw new NullArgumentException( "name" );
        if( name.isEmpty() ) throw new EmptyArgumentException( "name" );
        if( name.isBlank() ) throw new BlankArgumentException( "name" );

        switch( arg )
        {
            /*
             * When using guarding expressions, the code would not get better
             * to read and to understand, as the positive cases will be handled
             * all by the default case.
             */
            case null -> throw new NullArgumentException( name );
            case final CharSequence charSequence ->
            {
                if( charSequence.isEmpty() ) throw new EmptyArgumentException( name );
            }
            case final Collection<?> collection ->
            {
                if( collection.isEmpty() ) throw new EmptyArgumentException( name );
            }
            case final Map<?,?> map ->
            {
                if( map.isEmpty() ) throw new EmptyArgumentException( name );
            }
            case final Enumeration<?> enumeration ->
            {
                /*
                 * The funny thing with an Enumeration is that it could
                 * have been not empty in the beginning, but it may be
                 * empty (= having no more elements) now.
                 * The good thing is that Enumeration.hasMoreElements()
                 * will not change the state of the Enumeration - at least
                 * it should not do so.
                 */
                if( !enumeration.hasMoreElements() ) throw new EmptyArgumentException( name );
            }
            case final Optional<?> optional ->
            {
                /*
                 * This is different from the behaviour of
                 * requireNotEmptyArgument(Optional,String) as the 
                 * Optional will be returned here.
                 */
                if( optional.isEmpty() ) throw new EmptyArgumentException( name );
            }
            default ->
            {
                if( arg.getClass().isArray() )
                {
                    if( Array.getLength( arg ) == 0 ) throw new EmptyArgumentException( name );
                }
                else
                {
                    /*
                     * Other data types are not further processed; in
                     * particular, instances of Stream cannot be checked
                     * on being empty. This is because any operation on
                     * the Stream itself will change its state and may
                     * make the Stream unusable.
                     */
                }
            }
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireNotEmptyArgument()

    /**
     *  <p>{@summary Checks if the given argument {@code optional} of type
     *  {@link Optional}
     *  is {@null} or
     *  {@linkplain Optional#empty() empty}
     *  and throws a
     *  {@link NullArgumentException}
     *  if it is {@null}, or a
     *  {@link EmptyArgumentException}
     *  if it is empty.}</p>
     *  <p>Otherwise it returns the value of the {@code Optional}.</p>
     *  <p>This is different from the behaviour of
     *  {@link #requireNotEmptyArgument(Object,String)}
     *  with an instance of {@code Optional} as the argument to test.</p>
     *
     *  @param  <T> The type of the given {@code Optional} to check.
     *  @param  optional    The argument to check; can be {@null}.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @return The value of the argument if {@code optional} is not
     *      {@null}
     *      and not
     *      {@linkplain Optional#empty() empty}. This could be the empty
     *      string!
     *  @throws NullArgumentException   {@code optional} is {@null}.
     *  @throws EmptyArgumentException   {@code optional} is empty.
     */
    public static final <T> T requireNotEmptyArgument( @SuppressWarnings( "OptionalUsedAsFieldOrParameterType" ) final Optional<T> optional, final String name )
    {
        if( isNull( name ) ) throw new NullArgumentException( "name" );
        if( name.isEmpty() ) throw new EmptyArgumentException( "name" );
        if( name.isBlank() ) throw new BlankArgumentException( "name" );

        //---* Check for null *-------------------------------------------
        if( isNull( optional ) ) throw new NullArgumentException( name );
        final var retValue = optional.orElseThrow( () -> new EmptyArgumentException( name ) );

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  requireNotEmptyArgument()

    /**
     *  <p>{@summary Returns the first argument if it is not {@null},
     *  otherwise it returns the non-{@null} second argument.}</p>
     *  <p>This implementation behaves different from that in
     *  {@link java.util.Objects#requireNonNullElse(Object,Object)}
     *  as it will always check that the default is not {@null}.</p>
     *
     *  @param <T>  The type of the references.
     *  @param  obj An object reference.
     *  @param  defaultObj  Another object reference to be returned if the
     *      first argument is {@null}.
     *  @return The first argument if it is not {@null}, otherwise the
     *      second argument if it is not {@null}.
     *  @throws NullArgumentException   The {@code defaultObj} is {@null}.
     *
     *  @see    java.util.Objects#requireNonNullElse(Object,Object)
     *  @see    #mapFromNull(Object,Object)
     *  @see    #mapFromNull(Object,Supplier)
     */
    public static final <T> T requireNonNullElse( final T obj, final T defaultObj ) throws NullArgumentException
    {
        return java.util.Objects.requireNonNullElse( obj, requireNonNullArgument( defaultObj, "defaultObj" ) );
    }   //  requireNonNullElse()

    /**
     *  <p>{@summary Returns the first argument if it is not {@null},
     *  otherwise it returns the non-{@null} value returned by
     *  {@link Supplier#get() supplier.get()}.}</p>
     *  <p>This implementation behaves different from that in
     *  {@link java.util.Objects#requireNonNullElseGet(Object,Supplier) java.util.Objects.requireNonNullElseGet(Object,Supplier)}
     *  as it will always check that the supplier is not {@null}.</p>
     *
     *  @note   Although the provided {@code Supplier} may not be {@null},
     *      it may <i>return</i> {@null}.
     *
     *  @param <T>  The type of the reference.
     *  @param  obj An object reference.
     *  @param  supplier    The supplier of a non-{@null} object of type
     *      {code T} to return if the first argument is {@null}.
     *  @return The first argument if it is not {@null}, otherwise the
     *      value returned by a call to {@code supplier.get()} if it is
     *      not {@null}.
     *  @throws NullArgumentException   The {@code supplier} is {@null}.
     *  @throws NullPointerException    {@code obj} is {@null} and the
     *      return value of {@code supplier.get()} value is {@null}, too.
     *
     *  @see    #mapFromNull(Object,Supplier)
     */
    public static final <T> T requireNonNullElseGet( final T obj, final Supplier<? extends T> supplier ) throws NullArgumentException, NullPointerException
    {
        return java.util.Objects.requireNonNullElseGet( obj, requireNonNullArgument( supplier, "supplier" ) );
    }   //  requireNonNullElseGet()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, an
     *  {@link IllegalArgumentException}
     *  with a default message is thrown.} The validation is also
     *  responsible for the {@null}-check; that means, the method
     *  {@link Predicate#test(Object) test()}
     *  of the validation may be called with {@null} as the argument.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  arg The value to check; can be {@null}.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code name} or {@code validation}
     *      is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final <T> T requireValidArgument( final T arg, final String name, final Predicate<? super T> validation )
    {
        requireNotBlankArgument( name, "name" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( "Validation failed for '%s'".formatted( name ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, a
     *  {@link IllegalArgumentException}
     *  is thrown.} The message for the exception will be provided by the
     *  given {@code messageSupplier} that takes the {@code name} as the
     *  first argument and the value ({@code arg}) as the second argument
     *  to compose the message for the {@code IllegalArgumentException} in
     *  case the validation failed.</p>
     *  <p>The validation is also responsible for the {@null}-check; that
     *  means, the method
     *  {@link Predicate#test(Object) test()}
     *  of the validation may be called with {@null} as the argument.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  arg The value to check; can be {@null}.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @param  messageSupplier The function that generates the message
     *      for the exception.
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code name}, {@code validation}
     *      or {@code messageSupplier} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     *
     *  @since 0.25.11
     */
    @API( status = STABLE, since = "0.25.11" )
    public static final <T> T requireValidArgument( final T arg, final String name, final Predicate<? super T> validation, final BiFunction<? super String,? super T,String> messageSupplier )
    {
        requireNotBlankArgument( name, "name" );
        requireNonNullArgument( messageSupplier, "messageSupplier" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( messageSupplier.apply( name, arg ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, an
     *  {@link IllegalArgumentException}
     *  with a default message is thrown.}</p>
     *
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code name} or {@code validation}
     *      is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final double requireValidDoubleArgument( final double arg, final String name, final DoublePredicate validation )
    {
        requireNotBlankArgument( name, "name" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( "Validation failed for '%s'".formatted( name ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidDoubleArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, a
     *  {@link IllegalArgumentException}
     *  is thrown.} The message for the exception will be provided by the
     *  given {@code messageSupplier} that takes the {@code name} as the
     *  first argument and the value ({@code arg}) as the second argument
     *  to compose the message for the {@code IllegalArgumentException} in
     *  case the validation failed.</p>
     *
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @param  messageSupplier The function that generates the message
     *      for the exception.
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code name}, {@code validation}
     *      or {@code messageSupplier} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final double requireValidDoubleArgument( final double arg, final String name, final DoublePredicate validation, final BiFunction<? super String,? super Double,String> messageSupplier )
    {
        requireNotBlankArgument( name, "name" );
        requireNonNullArgument( messageSupplier, "messageSupplier" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( messageSupplier.apply( name, Double.valueOf( arg ) ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidDoubleArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, an
     *  {@link IllegalArgumentException}
     *  with a default message is thrown.}</p>
     *
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code name} or {@code validation}
     *      is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final int requireValidIntegerArgument( final int arg, final String name, final IntPredicate validation )
    {
        requireNotBlankArgument( name, "name" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( "Validation failed for '%s'".formatted( name ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidIntegerArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, a
     *  {@link IllegalArgumentException}
     *  is thrown.} The message for the exception will be provided by the
     *  given {@code messageSupplier} that takes the {@code name} as the
     *  first argument and the value ({@code arg}) as the second argument
     *  to compose the message for the {@code IllegalArgumentException} in
     *  case the validation failed.</p>
     *
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @param  messageSupplier The function that generates the message
     *      for the exception.
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code name}, {@code validation}
     *      or {@code messageSupplier} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final int requireValidIntegerArgument( final int arg, final String name, final IntPredicate validation, final BiFunction<? super String,? super Integer,String> messageSupplier )
    {
        requireNotBlankArgument( name, "name" );
        requireNonNullArgument( messageSupplier, "messageSupplier" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( messageSupplier.apply( name, Integer.valueOf( arg ) ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidIntegerArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, an
     *  {@link IllegalArgumentException}
     *  with a default message is thrown.}</p>
     *
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code name} or {@code validation}
     *      is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final long requireValidLongArgument( final long arg, final String name, final LongPredicate validation )
    {
        requireNotBlankArgument( name, "name" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( "Validation failed for '%s'".formatted( name ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidLongArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value, and
     *  if that fails, a
     *  {@link IllegalArgumentException}
     *  is thrown.} The message for the exception will be provided by the
     *  given {@code messageSupplier} that takes the {@code name} as the
     *  first argument and the value ({@code arg}) as the second argument
     *  to compose the message for the {@code IllegalArgumentException} in
     *  case the validation failed.</p>
     *
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @param  messageSupplier The function that generates the message
     *      for the exception.
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the validation.
     *  @throws NullArgumentException   {@code name}, {@code validation}
     *      or {@code messageSupplier} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final long requireValidLongArgument( final long arg, final String name, final LongPredicate validation, final BiFunction<? super String,? super Long,String> messageSupplier )
    {
        requireNotBlankArgument( name, "name" );
        requireNonNullArgument( messageSupplier, "messageSupplier" );

        if( !requireNonNullArgument( validation, "validation" ).test( arg ) )
        {
            throw new IllegalArgumentException( messageSupplier.apply( name, Long.valueOf( arg ) ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidLongArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value (that
     *  must not be {@null}), and if that fails, an
     *  {@link IllegalArgumentException}
     *  with a default message is thrown.}</p>
     *  <p>If the value is {@null}, the validation is never triggered.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code a} failed the validation.
     *  @throws NullArgumentException   {@code arg}, {@code name} or
     *      {@code validation} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final <T> T requireValidNonNullArgument( final T arg, final String name, final Predicate<? super T> validation )
    {
        requireNotBlankArgument( name, "name" );

        if( !requireNonNullArgument( validation, "validation" ).test( requireNonNullArgument( arg, "name" ) ) )
        {
            throw new IllegalArgumentException( "Validation failed for '%s'".formatted( name ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidNonNullArgument()

    /**
     *  <p>{@summary Applies the given validation on the given value (that
     *  must not be {@null}), and if that fails, a
     *  {@link IllegalArgumentException}
     *  is thrown.} The message for the exception will be provided by the
     *  given {@code messageSupplier} that takes the {@code name} as the
     *  first argument and the value ({@code arg}) as the second argument
     *  to compose the message for the {@code IllegalArgumentException} in
     *  case the validation failed.</p>
     *
     *  @param  <T> The type of the value to check.
     *  @param  arg The value to check.
     *  @param  name    The name of the argument; this is used for the
     *      error message.
     *  @param  validation  The validation
     *  @param  messageSupplier The function that generates the message
     *      for the exception.
     *  @return The value if the validation succeeds.
     *  @throws IllegalArgumentException {@code arg} failed the
     *      validation.
     *  @throws NullArgumentException   {@code arg}, {@code name},
     *      {@code validation} or {@code messageSupplier} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty String.
     */
    public static final <T> T requireValidNonNullArgument( final T arg, final String name, final Predicate<? super T> validation, final BiFunction<? super String,? super T,String> messageSupplier )
    {
        requireNotBlankArgument( name, "name" );
        requireNonNullArgument( messageSupplier, "messageSupplier" );

        if( !requireNonNullArgument( validation, "validation" ).test( requireNonNullArgument( arg, "name" ) ) )
        {
            throw new IllegalArgumentException( messageSupplier.apply( name, arg ) );
        }

        //---* Done *-----------------------------------------------------
        return arg;
    }   //  requireValidNonNullArgument()

    /**
     *  <p>{@summary Converts the given argument {@code object} into a
     *  {@link String},
     *  usually by calling its
     *  {@link Object#toString() toString()}
     *  method.} If the value of the argument is {@null}, the text
     *  &quot;null&quot; will be returned instead. Arrays will be
     *  converted to a String through calling the respective
     *  {@code toString()} method from
     *  {@link java.util.Arrays}
     *  (this distinguishes this implementation from
     *  {@link java.util.Objects#toString(Object,String) java.util.Objects.toString()}).
     *  Values of type
     *  {@link java.util.Date} or
     *  {@link java.util.Calendar}
     *  will be translated based on the default locale - whatever that is.
     *
     *  @param  object  The object; may be {@null}.
     *  @return The object's string representation.
     *
     *  @see java.util.Arrays#toString(boolean[])
     *  @see java.util.Arrays#toString(byte[])
     *  @see java.util.Arrays#toString(char[])
     *  @see java.util.Arrays#toString(double[])
     *  @see java.util.Arrays#toString(float[])
     *  @see java.util.Arrays#toString(int[])
     *  @see java.util.Arrays#toString(long[])
     *  @see java.util.Arrays#toString(Object[])
     *  @see java.util.Arrays#toString(short[])
     *  @see java.util.Arrays#deepToString(Object[])
     *  @see java.util.Locale#getDefault()
     *  @see org.tquadrat.foundation.lang.CommonConstants#NULL_STRING
     */
    public static final String toString( final Object object )
    {
        return toString( object, NULL_STRING );
    }   //  toString()

    /**
     *  <p>{@summary Converts the given argument {@code object} into a
     *  {@link String},
     *  usually by calling its
     *  {@link Object#toString() toString()}
     *  method.} If the value of the argument is {@null}, the text
     *  provided as the {@code nullDefault} argument will be returned
     *  instead.</p>
     *  <p>Arrays will be converted to a string through calling the
     *  respective {@code toString()} method from
     *  {@link java.util.Arrays}
     *  (this distinguishes this implementation from
     *  {@link java.util.Objects#toString(Object,String) java.util.Objects.toString(Object,String)}).</p>
     *  <p>Values of type
     *  {@link java.util.Date} or
     *  {@link java.util.Calendar}
     *  will be translated based on the
     *  {@link java.util.Locale#getDefault() default locale}
     *  – whatever that is.</p>
     *
     *  @param  object  The object; may be {@null}.
     *  @param  nullDefault The text that should be returned if
     *      {@code object} is {@null}.
     *  @return The object's string representation.
     *
     *  @see java.util.Arrays#toString(boolean[])
     *  @see java.util.Arrays#toString(byte[])
     *  @see java.util.Arrays#toString(char[])
     *  @see java.util.Arrays#toString(double[])
     *  @see java.util.Arrays#toString(float[])
     *  @see java.util.Arrays#toString(int[])
     *  @see java.util.Arrays#toString(long[])
     *  @see java.util.Arrays#toString(Object[])
     *  @see java.util.Arrays#toString(short[])
     *  @see java.util.Arrays#deepToString(Object[])
     *  @see java.util.Locale#getDefault()
     */
    public static final String toString( final Object object, final String nullDefault )
    {
        var retValue = requireNonNullArgument( nullDefault, "nullDefault" );
        if( nonNull( object ) )
        {
            final var objectClass = object.getClass();
            if( objectClass.isArray() )
            {
                if( objectClass == byte [].class )
                {
                    retValue = Arrays.toString( (byte []) object );
                }
                else if( objectClass == short [].class )
                {
                    retValue = Arrays.toString( (short []) object );
                }
                else if( objectClass == int [].class )
                {
                    retValue = Arrays.toString( (int []) object );
                }
                else if( objectClass == long [].class )
                {
                    retValue = Arrays.toString( (long []) object );
                }
                else if( objectClass == char [].class )
                {
                    retValue = Arrays.toString( (char []) object );
                }
                else if( objectClass == float [].class )
                {
                    retValue = Arrays.toString( (float []) object );
                }
                else if( objectClass == double [].class )
                {
                    retValue = Arrays.toString( (double []) object );
                }
                else if( objectClass == boolean [].class )
                {
                    retValue = Arrays.toString( (boolean []) object );
                }
                else
                {
                    retValue = deepToString( (Object []) object );
                }
            }
            else
            {
                retValue = object.toString();
            }
        }

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  toString()

    /**
     *  <p>{@summary Converts the given argument into a
     *  {@link String}
     *  using the given instance of
     *  {@link Stringer}.}
     *  If the value of the argument is {@null}, the text
     *  provided as the {@code nullDefault} argument will be returned
     *  instead.</p>
     *
     *  @param  <T> The type of the object.
     *  @param  value   The object; may be {@null}.
     *  @param  stringer    The method that is used to convert the given
     *      object to a String.
     *  @param  nullDefault The text that should be returned if
     *      {@code object} is {@null}.
     *  @return The object's string representation.
     */
    public static final <T> String toString( final T value, final Stringer<? super T> stringer, final String nullDefault )
    {
        requireNonNullArgument( nullDefault, "nullDefault" );

        final var retValue = nonNull( value ) ? requireNonNullArgument( stringer, "stringer" ).toString( value ) : nullDefault;

        //---* Done *-----------------------------------------------------
        return retValue;
    }   //  toString()
}
//  class Objects
