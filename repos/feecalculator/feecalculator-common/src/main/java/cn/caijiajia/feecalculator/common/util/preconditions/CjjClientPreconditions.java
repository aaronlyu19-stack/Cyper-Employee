package cn.caijiajia.feecalculator.common.util.preconditions;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

@SuppressWarnings({"WeakerAccess", "unused", "OverloadedVarargsMethod", "JavadocReference"})
@UtilityClass
public class CjjClientPreconditions {

    private static final ExceptionMaker<? extends RuntimeException> EXCEPTION_MAKER =
            ExceptionMakerUtils.getMaker();

    /**
     * @see com.google.common.base.Preconditions#checkArgument(boolean)
     */
    public static void checkArgument(final boolean expression) {
        checkArgument(expression, ExceptionMakerUtils.DEFAULT_IS_TRUE_EX_MESSAGE);
    }

    public static void checkArgument(final boolean expression, final ErrorCode errorCode) {
        if (!expression) {
            throw EXCEPTION_MAKER.make(errorCode, String.valueOf(errorCode.getValue()));
        }
    }
    
    /**
     * @see com.google.common.base.Preconditions#checkArgument(boolean, Object)
     */
    public static void checkArgument(final boolean expression, final Object errorMessage) {
        if (!expression) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_CHECK_ARGUMENT, String.valueOf(errorMessage));
        }
    }

    /**
     * @see com.google.common.base.Preconditions#checkArgument(boolean, String, Object...)
     */
    public static void checkArgument(
            final boolean expression,
            final String errorMessageTemplate,
            final Object... errorMessageArgs) {
        if (!expression) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_CHECK_ARGUMENT, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * @see #checkNotNull(Object)
     * @see org.springframework.util.Assert#notNull(Object, String)
     */
    public static <T> T notNull(final T reference) {
        return checkNotNull(reference);
    }

    /**
     * @see #notNull(Object)
     */
    public static <T> void notNull(final T reference, final Object errorMessage) {
        checkNotNull(reference, errorMessage);
    }

    /**
     * @see #notNull(Object)
     */
    public static <T> T notNull(
            final T reference, final String errorMessageTemplate, final Object... errorMessageArgs) {
        return checkNotNull(reference, errorMessageTemplate, errorMessageArgs);
    }

    /**
     * @see com.google.common.base.Preconditions#checkNotNull(Object)
     */
    public static <T> T checkNotNull(final T reference) {
        return checkNotNull(reference, ExceptionMakerUtils.DEFAULT_IS_NOT_NULL_EX_MESSAGE);
    }

    /**
     * @see com.google.common.base.Preconditions#checkNotNull(Object, Object)
     */
    public static <T> T checkNotNull(final T reference, final Object errorMessage) {
        if (reference == null) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_CHECK_NOT_NULL, String.valueOf(errorMessage));
        }
        return reference;
    }

    /**
     * @see com.google.common.base.Preconditions#checkNotNull(Object, String, Object...)
     */
    public static <T> T checkNotNull(
            final T reference, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (reference == null) {
            // If either of these parameters is null, the right thing happens anyway
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_CHECK_NOT_NULL, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
        return reference;
    }

    /**
     * @see #checkIsNull(Object)
     * @see org.springframework.util.Assert#isNull(Object)
     */
    public static <T> void isNull(final T reference) {
        checkIsNull(reference);
    }

    /**
     * @see #isNull(Object)
     */
    public static <T> void isNull(final T reference, final Object errorMessage) {
        checkIsNull(reference, errorMessage);
    }

    /**
     * @see #isNull(Object)
     */
    public static <T> void isNull(
            final T reference, final String errorMessageTemplate, final Object... errorMessageArgs) {
        checkIsNull(reference, errorMessageTemplate, errorMessageArgs);
    }

    /**
     * @see com.google.common.base.Preconditions#checkNotNull(Object)
     */
    public static <T> void checkIsNull(final T reference) {
        checkIsNull(reference, ExceptionMakerUtils.DEFAULT_IS_NULL_EX_MESSAGE, reference);
    }

    /**
     * @see com.google.common.base.Preconditions#checkNotNull(Object, Object)
     */
    public static <T> void checkIsNull(final T reference, final Object errorMessage) {
        if (reference != null) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_CHECK_IS_NULL, String.valueOf(errorMessage));
        }
    }

    /**
     * @see com.google.common.base.Preconditions#checkNotNull(Object, String, Object...)
     */
    public static <T> void checkIsNull(
            final T reference, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (reference != null) {
            // If either of these parameters is null, the right thing happens anyway
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_CHECK_IS_NULL, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }


    /**
     * @see org.apache.commons.lang3.Validate#isTrue(boolean)
     */
    public static void isTrue(final boolean expression) {
        isTrue(expression, ExceptionMakerUtils.DEFAULT_IS_TRUE_EX_MESSAGE);
    }

    /**
     * @see org.apache.commons.lang3.Validate#isTrue(boolean)
     */
    public static void isTrue(final boolean expression, final Object errorMessage) {
        if (!expression) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_IS_TRUE, String.valueOf(errorMessage));
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#isTrue(boolean)
     */
    public static void isTrue(final boolean expression, final String errorMessageTemplate,
                              final Object... errorMessageArgs) {
        if (!expression) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_IS_TRUE, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#isTrue(boolean)
     */
    public static void isFalse(final boolean expression) {
        isFalse(expression, ExceptionMakerUtils.DEFAULT_IS_FALSE_EX_MESSAGE);
    }

    /**
     * @see org.apache.commons.lang3.Validate#isTrue(boolean)
     */
    public static void isFalse(final boolean expression, ErrorCode errorCode) {
        if (expression) {
            throw EXCEPTION_MAKER.make(errorCode);
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#isTrue(boolean)
     */
    public static void isFalse(final boolean expression, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (expression) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_IS_FALSE, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }


    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(Object[], String, Object...)
     */
    public static <T> T[] notEmpty(final T[] array) {
        return notEmpty(array, ExceptionMakerUtils.DEFAULT_NOT_EMPTY_EX_MESSAGE);
    }

    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(Object[], String, Object...)
     */
    public static <T> T[] notEmpty(final T[] array, ErrorCode errorCode) {
        if (ArrayUtils.isEmpty(array)) {
            throw EXCEPTION_MAKER.make(errorCode);
        }
        return array;
    }

    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(Object[], String, Object...)
     */
    public static <T> T[] notEmpty(final T[] array, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (ArrayUtils.isEmpty(array)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_NOT_EMPTY, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
        return array;
    }


    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(Collection, String, Object...)
     */
    public static <T extends Collection<?>> void notEmpty(final T collection) {
        notEmpty(collection, ExceptionMakerUtils.DEFAULT_NOT_EMPTY_EX_MESSAGE);
    }

    public static <T extends Collection<?>> void notEmpty(final T collection, ErrorCode errorCode) {
        if (collection == null || collection.isEmpty()) {
            throw EXCEPTION_MAKER.make(errorCode);
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(Collection, String, Object...)
     */
    public static <T extends Collection<?>> void notEmpty(final T collection, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (collection == null || collection.isEmpty()) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_NOT_EMPTY, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(Map, String, Object...)
     */
    public static <T extends Map<?, ?>> void notEmpty(final T map) {
        notEmpty(map, ExceptionMakerUtils.DEFAULT_NOT_EMPTY_EX_MESSAGE);
    }


    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(Map, String, Object...)
     */
    public static <T extends Map<?, ?>> void notEmpty(final T map, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (map == null || map.isEmpty()) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_NOT_EMPTY, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(CharSequence, String, Object...)
     */
    public static <T extends CharSequence> void notEmpty(final T chars) {
        notEmpty(chars, ExceptionMakerUtils.DEFAULT_NOT_EMPTY_EX_MESSAGE);
    }

    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(CharSequence, String, Object...)
     */
    public static <T extends CharSequence> void notEmpty(final T chars, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (StringUtils.isEmpty(chars)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_NOT_EMPTY, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#notBlank(CharSequence, String, Object...)
     */
    public static <T extends CharSequence> T notBlank(final T chars) {
        return notBlank(chars, ExceptionMakerUtils.DEFAULT_NOT_BLANK_EX_MESSAGE);
    }

    /**
     * @see org.apache.commons.lang3.Validate#notBlank(CharSequence, String, Object...)
     */
    public static <T extends CharSequence> T notBlank(final T chars, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (StringUtils.isBlank(chars)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_NOT_BLANK, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
        return chars;
    }


    /**
     * @see org.apache.commons.lang3.Validate#isInstanceOf(Class, Object)
     */
    public static <T> T isInstanceOf(final Class<?> type, final T obj) {
        return isInstanceOf(type, obj, ExceptionMakerUtils.DEFAULT_IS_INSTANCE_OF_EX_MESSAGE, type.getName(), obj == null ? "null" : obj.getClass().getName());
    }

    /**
     * @see org.apache.commons.lang3.Validate#isInstanceOf(Class, Object, String, Object...)
     */
    public static <T> T isInstanceOf(final Class<?> type, final T obj, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (!type.isInstance(obj)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_IS_INSTANCE_OF, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
        return obj;
    }

    /**
     * @see org.apache.commons.lang3.Validate#isAssignableFrom(Class, Class)
     */
    public static void isAssignableFrom(final Class<?> superType, final Class<?> type) {
        isAssignableFrom(superType, type,
                ExceptionMakerUtils.DEFAULT_IS_ASSIGNABLE_EX_MESSAGE,
                type == null ? "null" : type.getName(), superType.getName());
    }

    /**
     * @see org.apache.commons.lang3.Validate#isAssignableFrom(Class, Class, String, Object...)
     */
    public static void isAssignableFrom(final Class<?> superType, final Class<?> type, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (!superType.isAssignableFrom(type)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_IS_ASSIGNABLE_FROM,
                    ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * @see org.apache.commons.lang3.Validate#notEmpty(CharSequence, String, Object...)
     * @see org.springframework.util.Assert#hasLength(String, String)
     */
    public static <T extends CharSequence> void hasLength(final T chars, final String errorMessageTemplate, final Object... errorMessageArgs) {
        notEmpty(chars, errorMessageTemplate, errorMessageArgs);
    }

    /**
     * @see org.apache.commons.lang3.Validate#notBlank(CharSequence, String, Object...)
     * @see org.springframework.util.Assert#hasLength(String, String)
     */
    public static <T extends CharSequence> T hasText(final T chars) {
        return notBlank(chars);
    }

    /**
     * @see org.apache.commons.lang3.Validate#notBlank(CharSequence, String, Object...)
     * @see org.springframework.util.Assert#hasLength(String, String)
     */
    public static <T extends CharSequence> T hasText(final T chars, final String errorMessageTemplate, final Object... errorMessageArgs) {
        return notBlank(chars, errorMessageTemplate, errorMessageArgs);
    }

    /**
     * @see org.springframework.util.Assert#doesNotContain(String, String, String)
     */
    public static void doesNotContain(final String textToSearch, final CharSequence substring) {
        doesNotContain(textToSearch, substring, ExceptionMakerUtils.DEFAULT_DOES_NOT_CONTAIN_EX_MESSAGE, textToSearch, substring);
    }

    /**
     * @see org.springframework.util.Assert#doesNotContain(String, String, String)
     */
    public static void doesNotContain(final String textToSearch, final CharSequence substring, final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (StringUtils.isNotEmpty(textToSearch) && StringUtils.isNotEmpty(substring) &&
                textToSearch.contains(substring)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_DOES_NO_CONTAIN, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }
    }

    /**
     * @see org.junit.Assert#fail(String)
     */
    public static <T> T fail() {
        return fail(ExceptionMakerUtils.DEFAULT_FAIL_EX_MESSAGE);
    }

    /**
     * do impossible assert
     *
     * @see org.junit.Assert#fail(String)
     */
    public static <T> T impossible() {
        return fail(ExceptionMakerUtils.DEFAULT_IMPOSSIBLE_EX_MESSAGE);
    }

    /**
     * @see org.junit.Assert#fail(String)
     */
    public static <T> T fail(final String errorMessageTemplate, final Object... errorMessageArgs) {
        throw EXCEPTION_MAKER.make(ErrorCode.ERR_FAIL, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
    }

    /**
     * do impossible assert
     *
     * @see org.junit.Assert#fail(String)
     */
    public static <T> T impossible(final Throwable cause) {
        return fail(ExceptionMakerUtils.DEFAULT_IMPOSSIBLE_EX_MESSAGE, cause);
    }

    /**
     * @see org.junit.Assert#fail(String)
     */
    public static <T> T fail(final Throwable cause) {
        return fail(ExceptionMakerUtils.DEFAULT_FAIL_EX_MESSAGE, cause);
    }

    /**
     * @see org.junit.Assert#fail(String)
     */
    public static <T> T fail(final String errorMessageTemplate, final Throwable cause, final Object... errorMessageArgs) {
        throw EXCEPTION_MAKER.make(ErrorCode.ERR_FAIL, cause, ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
    }

    /**
     * @see org.junit.Assert#assertEquals(String, Object, Object)
     */
    public static void assertEquals(final Object expected,
                                    final Object actual) {
        assertEquals(expected, actual, ExceptionMakerUtils.DEFAULT_ASSERT_EQUALS_EX_MESSAGE, expected, actual);
    }

    /**
     * @see org.junit.Assert#assertEquals(String, Object, Object)
     */
    public static void assertEquals(final Object expected,
                                    final Object actual,
                                    final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (!Objects.equals(expected, actual)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_ASSERT_EQUALS,
                    ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }

    }

    /**
     * @see org.junit.Assert#assertNotEquals
     */
    public static void assertNotEquals(final Object unexpected,
                                       final Object actual) {
        assertNotEquals(unexpected, actual, ExceptionMakerUtils.DEFAULT_ASSERT_NOT_EQUALS_EX_MESSAGE, unexpected);
    }

    /**
     * @see org.junit.Assert#assertNotEquals
     */
    public static void assertNotEquals(final Object unexpected,
                                       final Object actual,
                                       final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (Objects.equals(unexpected, actual)) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_ASSERT_NOT_EQUALS,
                    ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }

    }

    /**
     * @see org.junit.Assert#assertSame(String, Object, Object)
     */
    public static void assertSame(final Object expected,
                                  final Object actual) {
        assertSame(expected, actual, ExceptionMakerUtils.DEFAULT_ASSERT_SAME_EX_MESSAGE, expected, actual);
    }

    /**
     * @see org.junit.Assert#assertSame(String, Object, Object)
     */
    public static void assertSame(final Object expected,
                                  final Object actual,
                                  final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (expected != actual) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_ASSERT_SAME,
                    ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }

    }

    /**
     * @see org.junit.Assert#assertNotSame
     */
    public static void assertNotSame(final Object unexpected,
                                     final Object actual) {
        assertNotSame(unexpected, actual, ExceptionMakerUtils.DEFAULT_ASSERT_NOT_SAME_EX_MESSAGE, unexpected);
    }

    /**
     * @see org.junit.Assert#assertNotSame
     */
    public static void assertNotSame(final Object unexpected,
                                     final Object actual,
                                     final String errorMessageTemplate, final Object... errorMessageArgs) {
        if (unexpected == actual) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_ASSERT_NOT_SAME,
                    ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }

    }

    /**
     * @see org.eclipse.collections.impl.test.Verify#assertNegative
     */
    public static void assertNegative(final int value) {
        isTrue(value < 0, "%s is not negative", value);
    }

    /**
     * @see org.eclipse.collections.impl.test.Verify#assertPositive
     */
    public static void assertPositive(final int value) {
        isTrue(value > 0, "%s is not positive", value);
    }

    public static void notZero(final Number input) {
        assertNotEquals(0L, notNull(input).longValue());
    }

    public static void assertZero(final int value) {
        assertEquals(0L, value);
    }

    public static void assertZero(final int value, final String message) {
        assertEquals(0L, value, message, (Object[]) null);
    }

    /**
     * @see org.junit.Assert#assertEquals(long, long)
     */
    public static void assertEquals(final long expected,
                                    final long actual) {
        assertEquals(expected, actual, ExceptionMakerUtils.DEFAULT_ASSERT_EQUALS_EX_MESSAGE,
                new Object[]{expected, actual});
    }

    /**
     * @see org.junit.Assert#assertEquals(String, long, long)
     */
    public static void assertEquals(final long expected,
                                    final long actual,
                                    final String errorMessageTemplate, final Object[] errorMessageArgs) {
        if (expected != actual) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_ASSERT_EQUALS,
                    ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }

    }

    /**
     * @see org.junit.Assert#assertNotEquals(long, long)
     */
    public static void assertNotEquals(final long unexpected,
                                       final long actual) {
        assertNotEquals(unexpected, actual,
                ExceptionMakerUtils.DEFAULT_ASSERT_NOT_EQUALS_EX_MESSAGE, new Object[]{unexpected});
    }

    /**
     * @see org.junit.Assert#assertNotEquals(String, long, long)
     */
    public static void assertNotEquals(final long unexpected,
                                       final long actual,
                                       final String errorMessageTemplate, final Object[] errorMessageArgs) {
        if (unexpected == actual) {
            throw EXCEPTION_MAKER.make(ErrorCode.ERR_ASSERT_NOT_EQUALS,
                    ExceptionMakerUtils.format(errorMessageTemplate, errorMessageArgs));
        }

    }
}
