import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.SOURCE;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 *  <p>{@summary The marker annotation for methods that are meant to be
 *  overwritten in child classes.}</p>
 */
@Documented
@Retention( SOURCE )
@Target( METHOD )
public @interface MountPoint
{
    /**
     *  Optionally provides a short description on how to use this
     *  mount-point.
     *
     *  @return The description of the mount point.
     */
    String value() default "";

    /**
     *  Flag that indicates whether an overriding implementation should
     *  call the {@code super} implementation.
     *
     *  @return {@code true} if the {@code super} implementation should be
     *      called, {@code false} (the default) if not.
     */
    @API( status = STABLE, since = "0.25.12" )
    boolean shouldCallSuper() default false;
}
//  @interface MountPoint

/*
 *  End of File
 */