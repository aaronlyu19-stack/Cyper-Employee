package cn.caijiajia.channelcoreapi.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <pre>
 * bizflow业务流上下文基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/17
 */
@Getter
@Setter
public class BaseContext implements Serializable {

    private static final long serialVersionUID = 1189188985965031331L;
    /**
     * 执行日期
     */
    private String day;
}
