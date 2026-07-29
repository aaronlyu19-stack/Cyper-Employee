package cn.caijiajia.customercenter.base.util;


import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.EnumUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * 对象校验工具类
 * 包装了异常抛出处理
 */
@UtilityClass
public class ObjectCheckUtils {


    /**
     * 校验两个对象是否相等，如果不相等则抛出异常。
     *
     * @param o1                第一个待比较的对象
     * @param o2                第二个待比较的对象
     * @param isClientException 是否抛出客户端异常，如果为 true，则抛出客户端异常；否则抛出服务端异常。
     * @param errorResp         错误响应码枚举，包含错误代码和错误描述信息。
     * @param obj               错误描述信息中需要替换的参数，使用 String.format(errorResp.getDesc(), obj) 进行替换。
     * @throws CjjException 如果 o1 和 o2 不相等，则抛出异常，异常类型根据 isClientException 参数决定。
     */
    public void requireEquals(Object o1, Object o2, boolean isClientException, CodeEnum errorResp, Object... obj) {
        // 比较两个对象是否相等，不相等则抛出异常
        if (!Objects.equals(o1, o2)) {
            throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
        }
    }


    /**
     * 校验给定的布尔表达式是否为假。如果表达式为真，根据提供的错误响应代码和可变参数，可能会引发异常或进行其他错误处理。
     * 这个方法是requireFalse(boolean statement, boolean throwException, CodeEnum errorResp, Object... obj)的重载版本，
     * 默认情况下，当表达式为真时会抛出异常。
     *
     * @param statement 需要校验的布尔表达式。 如果为真，则抛出异常
     * @param errorResp 表示错误响应的CodeEnum枚举，包含了错误的代码信息。
     * @param obj       可变参数，用于进一步描述错误或传递给错误处理逻辑的其他信息。
     */
    public void requireFalse(boolean statement, CodeEnum errorResp, Object... obj) {
        requireFalse(statement, true, errorResp, obj); // 调用带throwException参数的重载方法，进行错误处理。
    }


    /**
     * 校验给定的布尔表达式是否为假，如果为真，则抛出异常。
     * 这个方法主要用于在某些条件不满足时，引发一个异常，可以根据需要指定异常类型和携带额外的错误信息。
     *
     * @param statement         需要校验的布尔表达式。
     * @param isClientException 抛出的异常是否是客户端异常。根据此参数决定抛出的异常是客户端可处理的还是服务器端异常。
     * @param errorResp         包含错误代码和描述的枚举对象，用于构造异常信息。
     * @param obj               用于错误描述格式化的对象数组，与错误描述中的占位符配合使用。
     */
    public void requireFalse(boolean statement, boolean isClientException, CodeEnum errorResp, Object... obj) {
        // 如果给定的表达式为真，则抛出异常
        if (statement) {
            throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
        }
    }

    /**
     * 确保给定的对象不为null，如果为null，则根据提供的错误响应码和可选参数抛出相应的异常。
     * 这是一个重载方法，它会调用另一个方法来执行实际的非空检查和错误处理逻辑。
     *
     * @param object    需要检查是否为null的对象。
     * @param errorResp 表示错误响应的CodeEnum枚举，提供了错误的详细信息。
     * @param obj       可选参数，可用于提供额外的错误上下文信息。
     */
    public void requireNotNull(Object object, CodeEnum errorResp, Object... obj) {
        requireNotNull(object, true, errorResp, obj);
    }


    /**
     * 检查传入的对象是否为null，如果为null则抛出异常。
     * 这个方法允许调用者指定抛出的异常类型是客户端异常还是服务器端异常，
     * 以及通过CodeEnum指定具体的错误代码和描述信息。
     *
     * @param object            需要检查是否为null的对象。
     * @param isClientException 指定当对象为null时，抛出的异常是否为客户端可处理的异常。
     * @param errorResp         包含错误代码和描述信息的CodeEnum枚举实例。
     * @param obj               用于错误描述信息格式化的参数数组。
     * @throws CjjException 如果对象为null，根据isClientException参数决定抛出的异常类型。
     */
    public void requireNotNull(Object object, boolean isClientException, CodeEnum errorResp, Object... obj) {
        if (object == null) {
            // 当检查的对象为null时，根据isClientException决定异常类型并抛出
            throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
        }
    }


    /**
     * 校验传入的字符串是否为空，如果为空则根据指定的错误响应进行处理。
     * 这是 requireNotEmpty 方法的一个重载版本，允许在检查字符串时附加更多的对象进行处理。
     *
     * @param string    需要检查的字符串，不能为空。
     * @param errorResp 指定的错误响应代码，当字符串为空时使用。
     * @param obj       可变参数，表示额外的对象数组，可用于进一步的处理或日志记录。
     */
    public void requireNotEmpty(String string, CodeEnum errorResp, Object... obj) {
        requireNotEmpty(string, true, errorResp, obj);
    }


    /**
     * 校验传入的字符串是否为空，如果为空则抛出异常。
     *
     * @param string            需要校验的字符串。
     * @param isClientException 是否抛出客户端异常。如果为true，则抛出客户端异常；否则抛出服务端异常。
     * @param errorResp         错误响应码枚举，包含错误代码和错误描述信息。
     * @param obj               错误描述信息中需要替换的参数，使用String.format进行参数替换。
     */
    public void requireNotEmpty(String string, boolean isClientException, CodeEnum errorResp, Object... obj) {
        // 当字符串为空时，根据isClientException决定抛出的异常类型
        if (string == null || string.isEmpty()) {
            throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
        }
    }

    /**
     * 校验集合对象不为空，如果为空则抛出异常。此为重载方法，调用时会自动检查集合是否为空，
     * 并且允许传递额外的参数用于错误处理或日志记录。
     *
     * @param collection 待校验的集合对象，不能为空。
     * @param errorResp  表示错误响应的枚举类型，通常用于指定错误码或错误信息。
     * @param obj        可变参数，用于传递额外的信息，可以是任意类型的对象。
     * @throws IllegalArgumentException 如果集合为空，抛出此异常。
     */
    public void requireNotEmpty(Collection collection, CodeEnum errorResp, Object... obj) {
        requireNotEmpty(collection, true, errorResp, obj);
    }


    /**
     * 检查给定的集合是否为空，如果为空则抛出异常。
     * 这个方法允许调用者指定抛出的异常类型是客户端异常还是服务器端异常，以及设置相应的错误代码和描述。
     *
     * @param collection        待检查的集合对象，不能为空或空集合。
     * @param isClientException 指定抛出的异常是否是客户端异常。如果是true，抛出的异常适合给客户端直接看到；如果是false，适合服务器内部使用。
     * @param errorResp         包含错误代码和描述的对象。错误描述可以使用格式化字符串，支持通过Object...参数传入的替换项。
     * @param obj               用于错误描述格式化的对象数组，可选。这些对象将被插入到错误描述字符串中。
     */
    public void requireNotEmpty(Collection collection, boolean isClientException, CodeEnum errorResp,
                                Object... obj) {
        // 如果集合为null或为空，则抛出异常
        if (collection == null || collection.isEmpty()) {
            throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
        }
    }


    /**
     * 检查集合是否为空，如果不为空，则根据指定条件抛出异常。
     *
     * @param collection        待检查的集合对象，可以为null。
     * @param isClientException 是否抛出客户端异常。如果为true，抛出的异常将面向客户端；否则，面向服务端。
     * @param errorResp         异常响应代码枚举，包含异常代码和描述信息。
     * @param obj               使用于异常描述信息格式化的对象数组，可变参数。
     */
    public void requireEmpty(Collection collection, boolean isClientException, CodeEnum errorResp,
                             Object... obj) {
        // 如果集合非空，根据isClientException决定抛出的异常类型
        if (collection != null && !collection.isEmpty()) {
            throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
        }
    }


    /**
     * 检查提供的Map是否为空，如果为空则抛出异常。
     * 此方法可以根据需求配置是否抛出客户端可识别的异常，并允许通过CodeEnum定义错误代码及描述。
     *
     * @param map               需要检查的Map对象，不能为空或空集合。
     * @param isClientException 指定当检查失败时是否抛出客户端可识别的异常。
     * @param errorResp         包含错误代码和描述的CodeEnum枚举实例，用于定义抛出异常时的信息。
     * @param obj               用于错误描述格式化的对象数组，可选，可以为空。
     */
    public void requireNotEmpty(Map map, boolean isClientException, CodeEnum errorResp, Object... obj) {
        // 如果map为null或为空，则抛出异常
        if (map == null || map.isEmpty()) {
            throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
        }
    }

    /**
     * 根据错误类型和错误信息生成对应的CjjException异常实例。
     *
     * @param isClientException 指示异常是来源于客户端还是服务器端。true表示客户端异常，false表示服务器端异常。
     * @param errorCode         错误码，用于标识具体的错误类型。
     * @param errorMsg          错误信息，用于描述错误的详细信息。
     * @return 返回一个CjjException的实例，根据isClientException的值，可能是CjjClientException或CjjServerException的实例。
     */
    private static CjjException makeCjjException(boolean isClientException, int errorCode, String errorMsg) {
        // 根据异常来源选择抛出的异常类型
        return isClientException ? new CjjClientException(errorCode, errorMsg) : new CjjServerException(errorCode, errorMsg);
    }

    /**
     * 根据给定的参数创建一个CjjException异常实例。
     *
     * @param isClientException 指示异常是否来源于客户端。true表示来源于客户端，false表示来源于服务端。
     * @param errorResp         包含错误代码和描述的CodeEnum枚举实例。
     * @param obj               用于格式化错误描述的可变参数对象。
     * @return 返回一个初始化好的CjjException异常实例。
     */
    public static CjjException makeCjjException(boolean isClientException, CodeEnum errorResp, Object... obj) {
        // 使用错误代码和格式化后的错误描述创建CjjException异常实例
        return makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
    }

    /**
     * 抛出Cjj异常的静态方法。
     * 根据传入的参数决定是抛出客户端异常还是服务器端异常，并使用给定的错误代码和描述格式化错误信息。
     *
     * @param isClientException 是否为客户端异常。如果为true，则抛出客户端异常；否则抛出服务器端异常。
     * @param errorResp         包含错误代码和描述的CodeEnum枚举实例。
     * @param obj               用于错误描述格式化的可变参数对象。
     * @throws CjjException 根据isClientException参数决定抛出的异常类型为客户端或服务器端的CjjException。
     */
    public static void throwCjjException(boolean isClientException, CodeEnum errorResp, Object... obj) {
        // 根据参数生成CjjException并抛出
        throw makeCjjException(isClientException, errorResp.getCode(), String.format(errorResp.getDesc(), obj));
    }

    /**
     * 检查指定的枚举类型是否有效。
     *
     * @param enumClass 枚举类的Class对象，不能为空。
     * @param enumName  枚举的名称，需要是enumClass中定义的枚举常量名，不能为空。
     * @param typeName  检查失败时，用于报错的类型名称，不能为空。
     *                  <p>
     *                  该方法首先通过enumClass和enumName获取对应的枚举常量，如果找不到，则抛出异常。
     *                  使用此方法可以确保传入的枚举名称是有效的，避免了直接使用字符串比较所带来的错误。
     */
    public static <E extends Enum<E>> void checkEnumType(Class<E> enumClass, String enumName, String typeName) {
        // 校验枚举常量是否有效，无效则抛出异常
        ObjectCheckUtils.requireNotNull(EnumUtils.getEnum(enumClass, enumName),
                CodeEnum.UNSUPPORTED_TYPE, typeName, enumName, EnumUtils.getEnumList(enumClass));
    }

}
