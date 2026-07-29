package cn.caijiajia.feecalculator.common.util.preconditions;

import cn.caijiajia.framework.exceptions.CjjException;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;


@UtilityClass
public class ExceptionMakerUtils {
    public static final String DEFAULT_NOT_EMPTY_EX_MESSAGE = "The input is empty";
    public static final String DEFAULT_NOT_BLANK_EX_MESSAGE = "The input character sequence is blank";
    public static final String DEFAULT_IS_FALSE_EX_MESSAGE = "The input expression is true";
    public static final String DEFAULT_IS_TRUE_EX_MESSAGE = "The input expression is false";
    public static final String DEFAULT_IS_NULL_EX_MESSAGE = "The input object is not null, but was:<%s>";
    public static final String DEFAULT_IS_NOT_NULL_EX_MESSAGE = "The input object is null";
    /**
     * @see org.apache.commons.lang3.Validate#DEFAULT_IS_INSTANCE_OF_EX_MESSAGE
     */
    public static final String DEFAULT_IS_INSTANCE_OF_EX_MESSAGE = "Expected type: %s, actual: %s";
    /**
     * @see org.apache.commons.lang3.Validate#DEFAULT_IS_ASSIGNABLE_EX_MESSAGE
     */
    public static final String DEFAULT_IS_ASSIGNABLE_EX_MESSAGE = "Cannot assign a %s to a %s";
    public static final String DEFAULT_DOES_NOT_CONTAIN_EX_MESSAGE = "Text to search %s contains %s";
    public static final String DEFAULT_FAIL_EX_MESSAGE = "FAIL!";
    public static final String DEFAULT_IMPOSSIBLE_EX_MESSAGE = "Impossible!";
    public static final String DEFAULT_ASSERT_EQUALS_EX_MESSAGE = "expected:<%s> but was:<%s>";
    public static final String DEFAULT_ASSERT_NOT_EQUALS_EX_MESSAGE = "Values should be different. Actual both are: %s";
    public static final String DEFAULT_ASSERT_SAME_EX_MESSAGE = "expected same:<%s> but was:<%s>";
    public static final String DEFAULT_ASSERT_NOT_SAME_EX_MESSAGE = "Values should not be same. Actual both are: %s";
    private static final ImmutableMap<String, ExceptionMaker<? extends CjjException>> EXCEPTION_MAKER_MAP =
            ImmutableMap.of("CjjClientPreconditions", createMaker(true),
                    "CjjServerPreconditions", createMaker(false));

    public static ExceptionMaker<? extends CjjException> createMaker(final boolean isClientException) {
        return isClientException ? new ClientExceptionMaker() : new ServerExceptionMaker();
    }

    /**
     * @see Preconditions#format
     */
    public static String format(String template, final Object... args) {
        if (ArrayUtils.isEmpty(args)) {
            return template;
        }
        template = String.valueOf(template); // null -> "null"

        // start substituting the arguments into the '%s' placeholders
        final StringBuilder builder = new StringBuilder(template.length() + 16 * args.length);
        int templateStart = 0;
        int i = 0;
        while (i < args.length) {
            final int placeholderStart = template.indexOf("%s", templateStart);
            if (placeholderStart == -1) {
                break;
            }
            builder.append(template, templateStart, placeholderStart);
            builder.append(args[i++]);
            templateStart = placeholderStart + 2;
        }
        builder.append(template.substring(templateStart));

        // if we run out of placeholders, append the extra args in square braces
        if (i < args.length) {
            builder.append(" [");
            builder.append(args[i++]);
            while (i < args.length) {
                builder.append(", ");
                builder.append(args[i++]);
            }
            builder.append(']');
        }

        return builder.toString();
    }

    /**
     * caller sensitive way to create the maker using reflection things
     * https://stackoverflow.com/a/31504776/4680436
     * <p>
     * It will make code a bit slower in startup,
     * but it makes all other code same except for class name, which is great.
     */
    public static ExceptionMaker<? extends RuntimeException> getMaker() {
        final StackTraceElement[] trace = Thread.currentThread().getStackTrace();
        final String simpleName = StringUtils.substringAfterLast(trace[2].getClassName(),
                ".");
        return Preconditions.checkNotNull(EXCEPTION_MAKER_MAP.get(simpleName));
    }
}
