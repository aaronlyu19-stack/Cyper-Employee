package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.config.service.file.vo.LendInfo;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbIncomeDetailNotify;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbIncomeNotify;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 收益
 * @author wuxiaoxing
 * @date 2024/5/15 14:32
 */
@Slf4j
@Service
public class KsqbIncomeService {

    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    private static final String INCOME_NOTIFY = "incomeNotify";
    private static final String INCOME_DETAIL_NOTIFY = "incomeDetailNotify";

    protected String getIncomeNotifyUrl() {
        return "/loan/gateway/provider/LOAN_HUANBEI/cash/credit/income/notify";
    }

    protected String getIncomeDetailNotifyUrl() {
        return "/loan/gateway/provider/LOAN_HUANBEI/cash/credit/income/detail/notify";
    }

    /**
     * 收益信息回调
     *
     * @param lendInfos 包含贷款信息的列表，每个贷款信息包含用户的收益金额。
     * @param fileDate  文件日期，用于确定收益计算的日期。
     */
    public void incomeNotify(List<FileInfo> lendInfos, String fileDate,String channel) {
        // 如果传入的贷款信息列表为空，则直接返回，不进行任何操作
        if (CollectionUtils.isEmpty(lendInfos)) {
            return;
        }

        // 初始化总收益金额，并转换收益日期格式
        BigDecimal totalAmount = new BigDecimal(0);
        String incomeDate = DateUtil.convert2Str(DateUtil.fromStr(fileDate, DateUtil.NYR), DateUtil.STANDARD_DATE_FORMAT);
        // 创建一个空的收益详情列表
        List<KsqbIncomeDetailNotify.IncomeDetail> incomeDetailList = Lists.newArrayList();
        // 遍历贷款信息列表，计算总收益，并构建收益详情列表
        for (FileInfo fileInfo : lendInfos) {
            LendInfo lendInfo = (LendInfo) fileInfo;
            // 判断放款成功
            if(0>=((LendInfo) fileInfo).getAmount()){
                continue;
            }
            BigDecimal incomeFen;
            if (1 == lendInfo.getFirstLend()) {
                //首借 0.027
                incomeFen = new BigDecimal(lendInfo.getAmount()).multiply(new BigDecimal("0.027"));
            } else {
                //复借 0.015
                incomeFen = new BigDecimal(lendInfo.getAmount()).multiply(new BigDecimal("0.015"));
            }
            totalAmount = totalAmount.add(incomeFen);
            // 根据用户ID查询通过的用户申请信息
            UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(lendInfo.getUserInfo().getCuid(), channel);
            // 构建收益详情对象
            KsqbIncomeDetailNotify.IncomeDetail incomeDetail = KsqbIncomeDetailNotify.IncomeDetail.builder()
                    .incomeFen(incomeFen.longValue())
                    .incomeTime(DateUtil.fromStr(lendInfo.getLentTime(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE).getTime())
                    .institutionCreditContractNo(userApply.getSerial())
                    .institutionLoanApplyNo(lendInfo.getOutOrdNo())
                    .build();
            // 将收益详情对象添加到列表
            incomeDetailList.add(incomeDetail);
        }
        // 构建收益通知对象
        KsqbIncomeNotify incomeNotify = KsqbIncomeNotify.builder()
                .incomeDate(incomeDate)
                .incomeAmount(totalAmount.longValue())
                .build();
        // 构建收益明细通知对象
        KsqbIncomeDetailNotify ksqbIncomeDetailNotify = KsqbIncomeDetailNotify.builder()
                .incomeDate(incomeDate)
                .incomeDetailList(incomeDetailList)
                .build();

        // 获取渠道配置信息，用于后续的通知
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        try {
            // 发送收益结果通知
            configNotifyService.egressPost(channel, egressAlias, INCOME_NOTIFY, getIncomeNotifyUrl(), JSON.toJSONString(incomeNotify)
                    , Maps.newHashMap(), null, true);

            // 发送收益明细结果通知
            configNotifyService.egressPost(channel, egressAlias, INCOME_DETAIL_NOTIFY, getIncomeDetailNotifyUrl(), JSON.toJSONString(ksqbIncomeDetailNotify)
                    , Maps.newHashMap(), null, true);
        }catch (Exception e){
            log.error("{}推送收益失败{}",fileDate,e.getMessage());
        }

    }
}
