package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import com.alibaba.excel.support.ExcelTypeEnum;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2020-04-14.
 */
@Service
public class CiticcfcFixSettleService {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;


    public void fixSettleInterest(String dataStr) {
        StringBuilder stringBuilder = new StringBuilder(BankEnum.CITICCFC.name()).append("/").append(dataStr).append(".xlsx");
        String fileName = stringBuilder.toString();
        List<FixSettleBo> fixSettleBos = downloadString(fileName);
        for (FixSettleBo fixSettleBo : fixSettleBos) {
            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(fixSettleBo.getLoanReceiptNo());
            if (order != null) {
                StagePlan stagePlan = queryFirstPlan(order);
                if (stagePlan != null) {
                    Integer settleInterest = MoneyUtil.yuan2Fen(new BigDecimal(fixSettleBo.getInterest()));
                    StagePlan newPlan = new StagePlan();
                    newPlan.setId(stagePlan.getId());
                    newPlan.setActualAmount(stagePlan.getPrincipal() + settleInterest);
                    stagePlanMapper.updateByPrimaryKeySelective(newPlan);
                } else {
                    throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
                }
            } else {
                throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
            }
        }
    }

    private StagePlan queryFirstPlan(StageOrder order) {
        Date fundRepayDay = DateUtils.stringToDate("2020-04-14 00:00:00", DateStyle.YYYY_MM_DD_HH_MM_SS);
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo()).andFundRepaidTimeEqualTo(fundRepayDay)
                .andFundEqualTo(order.getFund());
        stagePlanExample.setOrderByClause("stage_no limit 1");
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return null;
        }

        return stagePlans.get(0);
    }


    /**
     * 返回文件内容的字符串
     *
     * @param fileName
     * @return
     */
    public List<FixSettleBo> downloadString(String fileName) {
        if (s3Service.doesObjectExist(bucketName, fileName)) {
            try (InputStream inputStream = s3Service.downloadFile(bucketName, fileName)) {
                List<Object> objects = EasyExcelUtil.readExcelWithModel(inputStream, FixSettleBo.class, ExcelTypeEnum.XLSX);
                List<FixSettleBo> buyBackOrders = (List)objects;
                return buyBackOrders;
            } catch (Exception e) {
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE,ErrorResponse.SYSTEM_ERROR_MSG);
            }
        }
        return null;
    }



    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FixSettleBo extends BaseRowModel {
        @ExcelProperty(value = {"借据号"},index = 0)
        private String loanReceiptNo;
        @ExcelProperty(value = {"利息"},index = 1)
        private String interest;
    }
}
