package cn.caijiajia.payment.vo.cbs;

import cn.caijiajia.payment.common.enums.CbsModifyTypeEnum;
import cn.caijiajia.payment.common.enums.CbsStatusEnum;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * CBS联行号同步响应
 * 用于接收外部银行接口的响应
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
public class CbsSyncResponse implements IBaseResult {

    /**
     * 是否成功
     */
    private boolean result;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 联行号数据列表
     */
    private List<CbsSyncDataItem> data;

    /**
     * 联行号数据项
     */
    @Getter
    @Setter
    public static class CbsSyncDataItem {
        /**
         * 主键ID（外部数据源）
         */
        private Long id;

        /**
         * 银行行别代码
         */
        private String bankCode;

        /**
         * 6位城市码
         */
        private String cityCode;

        /**
         * 联行号
         */
        private String cnapsCode;

        /**
         * 联行号类型
         */
        private String cnapsCodeType;

        /**
         * 删除标记
         */
        private Boolean deleted;

        /**
         * 联行号类别
         */
        private String type;

        /**
         * 结束日期
         */
        private Date expiredDate;

        /**
         * 网点全名
         */
        private String fullName;

        /**
         * 联行号更新时间
         */
        private Date modifyDate;

        /**
         * 变更类别：I-新增/U-更新/D-作废
         */
        private CbsModifyTypeEnum modifyType;

        /**
         * 关联联行号
         */
        private String relateCode;

        /**
         * 行号状态：A-正常，其他异常
         */
        private CbsStatusEnum status;

        /**
         * 有效日期（时间戳）
         */
        private Date validDate;

        /**
         * 银行类型名称
         */
        private String bankTypeName;

        /**
         * 省份代码
         */
        private String provinceCode;

        /**
         * 城市名称
         */
        private String cityName;

        /**
         * 省份名称
         */
        private String provinceName;
    }
}
