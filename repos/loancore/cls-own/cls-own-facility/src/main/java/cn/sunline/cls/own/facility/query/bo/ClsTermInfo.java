package cn.sunline.cls.own.facility.query.bo;

import cn.sunline.cls.infrastructure.shared.model.*;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 通用分期信息查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@Getter
@Setter
public class ClsTermInfo {

    /**
     * 分期号
     */
    private String termId;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 分期表
     */
    private ClsTerm clsTerm;
    /**
     * 分期标签表
     */
    private ClsTermTag clsTermTag;
    /**
     * 分期扩展表
     */
    private ClsTermExt clsTermExt;

}
