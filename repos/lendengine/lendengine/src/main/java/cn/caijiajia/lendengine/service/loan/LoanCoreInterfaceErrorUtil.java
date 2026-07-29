package cn.caijiajia.lendengine.service.loan;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.sunline.rpc.common.txn.process.RespInfo;
import org.apache.commons.lang3.StringUtils;

/**
 * loancore接口结果code内部转化
 *
 * @author fuxiaofei
 * at 2022/7/22 2:16 下午
 */
public class LoanCoreInterfaceErrorUtil {

    /**
     * 用户在借额度超限时，loancore传回的错误码
     */
    private static final String LEND_LIMIT_TRANSFINITE_ERROR_CODE = "WDCS_001";
    /**
     * 定价超过产品上限，loancore传回的错误码
     */
    private static final String FEE_LIMIT_TRANSFINITE_ERROR_CODE = "WDCS_002";


    public static void throwExceptionByErrorCode(RespInfo respInfo) {
        if (respInfo == null || StringUtils.equals(respInfo.getRespCode(), LEND_LIMIT_TRANSFINITE_ERROR_CODE)) {
            throw ExceptionUtils.newClientExceptionWithMsg(ErrorRspCode.LEND_LIMIT_TRANSFINITE, respInfo.getRespDesc());
        }
        if (respInfo == null || StringUtils.equals(respInfo.getRespCode(), FEE_LIMIT_TRANSFINITE_ERROR_CODE)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PRICING_TRANSFINITE_PRODUCT_FEE_LIMIT, respInfo.getRespDesc());
        }
    }

}