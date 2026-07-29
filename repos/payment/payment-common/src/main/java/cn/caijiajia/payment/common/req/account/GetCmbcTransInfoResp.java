package cn.caijiajia.payment.common.req.account;

import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @author GengZhuozhuo
 * @date 2021-01-06
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class GetCmbcTransInfoResp implements ILogExtend {

    private AccountTansInfoRespInfo info;

    private List<AccountTansInfoRespNtqtsinfz> ntstllstzList;

    /**
     * 断点信息，根据断点判断是否需要继续查询
     */
    private BreakPointInfoBo breakPointInfoResp;

    /**
     * 断点信息，查询账号下子账号信息
     */
    private List<BreakPointInfoBo> subBreakPointInfoRespList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        int ntstllstzListSize = 0;
        if (!CollectionUtils.isEmpty(ntstllstzList)) {
            ntstllstzListSize = ntstllstzList.size();
        }

        logExtendParams.put("ntstllstzListSize", ntstllstzListSize);

        return logExtendParams;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class AccountTansInfoRespInfo {
        /**
         * 函数名
         */
        private String funName;

        /**
         * 数据格式 2：xml格式三
         */
        private int dateType;

        /**
         * 返回代码
         */
        private String retCode;

        /**
         * 错误信息
         */
        private String retMsg;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class AccountTansInfoRespNtqtsinfz {

        /**
         * 交易日
         */
        private String etyDat;

        /**
         * 交易时间
         */
        private String etyTim;

        /**
         * 开始计息的日期
         */
        private String vltDat;

        /**
         * 交易类型
         */
        private String trsCod;

        /**
         * 摘要
         */
        private String naryur;

        /**
         * 借方金额
         */
        private String trsAmtd;

        /**
         * 贷方金额
         */
        private String trsAmtc;

        /**
         * 借贷标记, C:贷；D:借
         */
        private String amtCdr;

        /**
         * 余额
         */
        private String trsBlv;

        /**
         * 流水号
         */
        private String refNbr;

        /**
         * 流程实例号
         */
        private String reqNbr;

        /**
         * 业务名称
         */
        private String busNam;

        /**
         * 用途
         */
        private String nusAge;

        /**
         * 业务参考号
         */
        private String yurRef;

        /**
         * 业务摘要
         */
        private String busNar;

        /**
         * 业务摘要
         */
        private String otrNar;

        /**
         * 收/付方开户地区
         */
        private String crpyBbk;

        /**
         * 收/付方名称
         */
        private String rpyNam;

        /**
         * 收/付方帐号
         */
        private String rpyAcc;

        /**
         * 收/付方开户行行号
         */
        private String rpyBbn;

        /**
         * 收/付方开户行名
         */
        private String rpyBnk;

        /**
         * 收/付方开户行地址
         */
        private String rpyAdr;

        /**
         * 母/子公司所在地区
         */
        private String cgsbBbk;

        /**
         * 母/子公司帐号
         */
        private String gsbAcc;

        /**
         * 母/子公司名称
         */
        private String gsbNam;

        /**
         * 信息标志
         */
        private String infFlg;

        /**
         * 有否附件信息标志
         */
        private String athFlg;

        /**
         * 票据号
         */
        private String chkNbr;

        /**
         * 冲帐标志
         */
        private String rsvFlg;

        /**
         * 扩展摘要
         */
        private String narExt;

        /**
         * 交易分析码
         */
        private String trsanl;

        /**
         * 商务支付订单号
         */
        private String refSub;

        /**
         * 企业识别码
         */
        private String frmCod;
    }
}
