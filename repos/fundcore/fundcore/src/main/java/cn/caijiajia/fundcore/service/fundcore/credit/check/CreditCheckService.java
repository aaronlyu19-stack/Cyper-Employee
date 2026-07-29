package cn.caijiajia.fundcore.service.fundcore.credit.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.cutline.focusloan.ApplyCreditInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 授信检查
 *
 * @Author wangjingyuan
 * @Date 2019-08-06 14:51
 * @Version 1.0
 **/
@Slf4j
@Service
public class CreditCheckService {

    @Autowired
    private Configs configs;
    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 处理中状态
     */
    private static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList();

    static {
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.CREATED.name());
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.PROCESSING.name());
    }

    /**
     * 判断业务流程
     *
     * @param lendTransBo
     * @return YesNoEnum代表是否已授信；CreditStatusEnum代表业务是否继续向下
     */
    public Tuple<YesNoEnum, CreditStatusEnum> curCreditStatus(LendTransBo lendTransBo) {
        List<String> onceCreditApply = configs.getOnceCreditApply();
        if (!CollectionUtils.isEmpty(onceCreditApply)
                && onceCreditApply.contains(lendTransBo.getBank())) {
            CreditStatusEnum curStatus = onceCreditApply(lendTransBo);
            if (curStatus == CreditStatusEnum.PROCESSING) {
                throw new CjjClientException(ErrorResponse.ONCE_CREDIT_PROCESSING_ERR_CODE,
                        String.format("用户%s正在执行授信", lendTransBo.getUid()));
            }
            YesNoEnum needCredit = (curStatus == CreditStatusEnum.EXPIRED ||
                    curStatus == CreditStatusEnum.UNCREATED) ?
                    YesNoEnum.NO : YesNoEnum.YES;
            return new Tuple<>(needCredit, curStatus);
        }
        // 笔笔授信需要创建授信，默认状态为未授信未创建授信记录
        return new Tuple<>(YesNoEnum.NO, CreditStatusEnum.UNCREATED);
    }

    /**
     * 非笔笔授信
     *
     * @param lendTransBo
     * @return
     */
    private CreditStatusEnum onceCreditApply(LendTransBo lendTransBo) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo != null) {
            String creditStatus = creditInfo.getCreditStatus();
            if (CREDIT_PROCESSING_STATUS.contains(creditStatus)) {
                // 处理中状态
                log.warn("用户{}存在非终态授信记录,status={}", lendTransBo.getUid(), creditStatus);
                return CreditStatusEnum.PROCESSING;
            } else if (CreditStatusEnum.SUCCESS.name().equals(creditStatus)
                    || CreditStatusEnum.AUTHORIZED.name().equals(creditStatus)) {
                // 授信成功 或 授权
                // 判断是否已失效
                if (!Strings.isNullOrEmpty(creditInfo.getRsv2())) {
                    Date creditEndDt = DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD);
                    if (creditEndDt.before(new Date())) {
                        return CreditStatusEnum.EXPIRED;
                    }
                }
                return CreditStatusEnum.SUCCESS;
            } else {
                // 授信失败 或 拒绝 或 过期
                return CreditStatusEnum.FAILURE;
            }
        } else {
            return CreditStatusEnum.UNCREATED;
        }
    }

    /**
     * 断直连授信模式标识
     *
     * @param extraData  授信申请的数据
     * @param lendTransBo 上下文
     * @return true命中断直连
     */
    public boolean getCutLineModeFlag(String extraData, LendTransBo lendTransBo) {
        if (StringUtils.isNotBlank(extraData)) {
            // 取出授信申请的数据
            Map<String, Object> applyCreditMap = JSON.parseObject(extraData, new TypeReference<Map<String, Object>>() {
            });

            if (MapUtil.isEmpty(applyCreditMap)) {
                return false;
            }

            if (applyCreditMap.containsKey(CutLineConstant.BUSINESS_MODE) && applyCreditMap.containsKey(CutLineConstant.EXECUTE_MODE)) {
                String businessMode = (String) applyCreditMap.get(CutLineConstant.BUSINESS_MODE);
                String executeMode = (String) applyCreditMap.get(CutLineConstant.EXECUTE_MODE);
                if(Objects.nonNull(lendTransBo)){
                    lendTransBo.getLendForm().setCutLineMode(businessMode);
                    lendTransBo.getLendForm().setExecuteMode(executeMode);
                }
                return true;
            }
        }
        return false;
    }
}