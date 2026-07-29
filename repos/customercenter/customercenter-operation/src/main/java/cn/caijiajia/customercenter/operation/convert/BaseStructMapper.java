package cn.caijiajia.customercenter.operation.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper(componentModel = "spring")
public class BaseStructMapper {
    /**
     * 将LocalDateTime类型转换为字符串格式。
     *
     * @param localDateTime 指定的LocalDateTime实例，如果为null，则返回null。
     * @return 返回按照"yyyy-MM-dd HH:mm:ss"格式格式化后的字符串，如果输入为null，则返回null。
     */
    @Named("localDateTimeToString")
    String localDateTimeToString(LocalDateTime localDateTime) {
        // 检查输入的LocalDateTime是否为null
        if (localDateTime == null) {
            return null;
        }
        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 使用定义的格式格式化LocalDateTime并返回
        return localDateTime.format(formatter);
    }

}
