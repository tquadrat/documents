import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.CONSTRUCTOR;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.LOCAL_VARIABLE;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.MODULE;
import static java.lang.annotation.ElementType.PACKAGE;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.RECORD_COMPONENT;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.ElementType.TYPE_PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 *  <p>{@summary This annotation allows to add information about applied 
 *  fixes (aka. &quot;Change Requests&quot;) to a program element.}</p>
 *  <p>This annotation does not appear in the Javadoc documentation of the
 *  annotated program elements.</p>
 */
@Retention( RUNTIME )
@Target( {ANNOTATION_TYPE, CONSTRUCTOR, FIELD, LOCAL_VARIABLE, METHOD, MODULE, PACKAGE, PARAMETER, RECORD_COMPONENT, TYPE, TYPE_PARAMETER, TYPE_USE} )
@Repeatable( ChangeRequestList.class )
public @interface CR
{
        /*---------------*\
    ====** Inner Classes **================================================
        \*---------------*/
    /**
     *  <p>{@summary Types of change requests.}</p>
     */
    public enum CRType
    {
        /**
         *  <p>{@summary The implementation of a generic change 
         *  request.}</p>
         */
        CR,

        /**
         *  <p>{@summary A bug fix.}</p>
         */
        BUG,

        /**
         *  <p>{@summary A patch for debugging purposes; perhaps only 
         *  temporary.}</p>
         */
        DEBUG,

        /**
         *  <p>{@summary The implementation of an enhancement request.}</p>
         */
        ENH,

        /**
         *  <p>{@summary A field service patch.}</p>
         */
        FSP,

        /**
         *  <p>{@summary A maintenance patch.}</p>
         */
        PATCH,

        /**
         *  <p>{@summary A change that was required by a new version of the
         *  product.} Use this type if there is no change request id for
         *  this particular change. Use the new version as the
         *  {@linkplain #id() id}.</p>
         */
        VERSION 
    }
    //  enum CRType

        /*------------*\
    ====** Attributes **===================================================
        \*------------*/
    /**
     *  <p>{@summary An optional comment regarding the change.}</p>
     *
     *  @return The comment.
     */
    String comment() default "";

    /**
     *  <p>{@summary The date when the change was applied, in the format
     *  &quot;YYYY-mm-dd&quot;.} Will be ignored if empty.</p>
     *
     *  @return The change date.
     *
     *  @see java.util.Formatter
     */
    String date() default "";

    /**
     *  <p>{@summary The id for the change request as provided by the
     *  respective tracking system.}</p>
     *
     *  @return The change request id.
     */
    String id();

    /**
     *  <p>{@summary The type for the change request.}</p>
     *
     *  @return The type of the change request.
     */
    CRType type() default CRType.CR;
}
//  @interface BUG

/*
 *  End of File
 */