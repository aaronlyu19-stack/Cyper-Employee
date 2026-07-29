package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.util.DateUtil;
import org.mapstruct.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

/**
 * mapstruct中日期转换
 *
 * @author wangtaotao
 */
@Mapper(componentModel = "spring")
public abstract class DateBeanMapper {

    /**
     * LocalDate转Date
     *
     * @param date
     * @return
     */
    public LocalDate toLocalDate(Date date) {
        return Optional.ofNullable(date).map(DateUtil::toLocalDate).orElse(null);
    }

    /**
     * LocalDateTime转Date
     *
     * @param date
     * @return
     */
    public LocalDateTime toLocalDateTime(Date date) {
        return Optional.ofNullable(date).map(DateUtil::toLocalDateTime).orElse(null);
    }

    /**
     * Date转LocalDate
     *
     * @param date
     * @return
     */
    public Date toDate(LocalDate date) {
        return Optional.ofNullable(date).map(DateUtil::toDate).orElse(null);
    }

    /**
     * Date转LocalDateTime
     *
     * @param date
     * @return
     */
    public Date toDate(LocalDateTime date) {
        return Optional.ofNullable(date).map(DateUtil::toDate).orElse(null);
    }
}