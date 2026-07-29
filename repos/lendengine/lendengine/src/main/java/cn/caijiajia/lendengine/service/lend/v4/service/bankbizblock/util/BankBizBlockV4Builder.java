package cn.caijiajia.lendengine.service.lend.v4.service.bankbizblock.util;

import cn.caijiajia.bankgateway.common.constant.SupplementItemEnum;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.constant.LendBlockSupplierEnum;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 资方补件阻断工具类
 *
 * @author fuxiaofei
 * at 2022/4/11 5:32 下午
 */
public class BankBizBlockV4Builder {

    /**
     * 借款提交资金阻断补件接口通过编码
     */
    private final static String LEND_SUBMIT_SUPPLEMENT_BANK_PASS_CODE = "0";

    /**
     * 借款提交资金阻断补件接口补件项强制补件类型编码
     */
    private final static String LEND_SUBMIT_SUPPLEMENT_BANK_SUPPLEMENT_FORCE_CODE = "0";

    /**
     * 借款提交资金阻断补件接口补件项非强制补件类型编码
     */
    private final static String LEND_SUBMIT_SUPPLEMENT_BANK_SUPPLEMENT_COMMON_CODE = "1";

    /**
     * 降级时默认返回的数据
     *
     * @return 补件项为空的结果集
     */
    public static SupplementItemsResp buildDefaultBankBizBlockResultResp() {
        SupplementItemsResp supplementItemsResp = new SupplementItemsResp();
        supplementItemsResp.setBlockType(LEND_SUBMIT_SUPPLEMENT_BANK_PASS_CODE);
        return supplementItemsResp;
    }

    /**
     * 资方补件结果转换为统一补件输出结果
     *
     * @param httpFuseResp 资方补件请求结果
     * @return 统一补件输出结果
     */
    public static LendRiskBlockOutputForLendSubmit buildLendBankBlockOutputForLendSubmit(HttpFuseResp<SupplementItemsResp> httpFuseResp) {
        LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit = new LendRiskBlockOutputForLendSubmit();
        SupplementItemsResp resp = httpFuseResp.getData();
        blockOutputForLendSubmit.setFused(httpFuseResp.isFused());
        blockOutputForLendSubmit.setDesc(httpFuseResp.getFuseDesc());
        if (resp == null) {
            resp = buildDefaultBankBizBlockResultResp();
        }
        // 是否阻断判断
        if (!StringUtils.equals(resp.getBlockType(), LEND_SUBMIT_SUPPLEMENT_BANK_PASS_CODE)) {
            blockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.BLOCK);
        } else {
            blockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        }
        List<ExecutionItemV2> executionItemV2s = blockOutputForLendSubmit.fetchExecutionItemV2List();
        Map<SupplementItemEnum, String> supplementItems = resp.getSupplementItems();
        if (supplementItems != null && !supplementItems.isEmpty()) {
            supplementItems.forEach((item, type) -> {
                ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
                executionItemV2.setSupplier(LendBlockSupplierEnum.BANK.name());
                executionItemV2.setReason(item.getDesc());
                executionItemV2.setCode(item.name());
                if (!StringUtils.equals(LEND_SUBMIT_SUPPLEMENT_BANK_SUPPLEMENT_FORCE_CODE, type)) {
                    executionItemV2.setType(ExecutionItemTypeV2.COMMON.name());
                } else {
                    executionItemV2.setType(ExecutionItemTypeV2.FORCE.name());
                }
                executionItemV2s.add(executionItemV2);
            });
        }
        return blockOutputForLendSubmit;
    }
}
