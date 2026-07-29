package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.bo.reconciliation.XwyhPostLoanStatusBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Created by zhanghao on 2019/8/27.
 */
@Service
public class XwyhHandleSuccessOrder extends XwyhCommonHandleFileService {
    private final static String PART_FILE_NAME = "_loan_status_i.";

    @Autowired
    private StageOrderService stageOrderService;

    private List<StageOrder> stageOrderList = Lists.newLinkedList();

    public Integer execute(Date date) {
        try {
            execute0(date);
            String dateStr = DateUtils.dateToString(date, DateStyle.YYYYMMDD);
            List<XwyhPostLoanStatusBo> xwyhPostLoanStatusBos = getPostLoanStatusBos(stageOrderList, dateStr);
            writeDataToTmpFile(xwyhPostLoanStatusBos, getFilePath(dateStr, getPartFileName(PART_FILE_NAME), SUFFIX), false);
            return xwyhPostLoanStatusBos.size();
        } finally {
            stageOrderList.clear();
        }
    }

    private List<XwyhPostLoanStatusBo> getPostLoanStatusBos(List<StageOrder> stageOrderList, String dateStr) {
        List<XwyhPostLoanStatusBo> xwyhPostLoanStatusBos = Lists.newLinkedList();
        for (StageOrder stageOrder : stageOrderList) {
            XwyhPostLoanStatusBo postLoanStatusBo = new XwyhPostLoanStatusBo();
            postLoanStatusBo.setParOrderNo(stageOrder.getStageOrderNo());
            postLoanStatusBo.setXwOrderNo(stageOrder.getFundAccountNo());
            postLoanStatusBo.setTotalStage(stageOrder.getTotalStage());
            postLoanStatusBo.setCurrentStage(1);
            postLoanStatusBo.setDuePrin(BigDecimal.ZERO);
            postLoanStatusBo.setDueInt(BigDecimal.ZERO);
            postLoanStatusBo.setDueFee(BigDecimal.ZERO);
            postLoanStatusBo.setRepayPrin(BigDecimal.ZERO);
            postLoanStatusBo.setRepayInt(BigDecimal.ZERO);
            postLoanStatusBo.setRepayFee(BigDecimal.ZERO);
            postLoanStatusBo.setUndrawnPrin(MoneyUtil.fen2Yuan(stageOrder.getAmount()));
            postLoanStatusBo.setOverdueDays(0);
            postLoanStatusBo.setOverduePrin(BigDecimal.ZERO);
            postLoanStatusBo.setOverdueInt(BigDecimal.ZERO);
            postLoanStatusBo.setOverdueFee(BigDecimal.ZERO);
            postLoanStatusBo.setStatus("正常");
            postLoanStatusBo.setReportDate(dateStr);
            xwyhPostLoanStatusBos.add(postLoanStatusBo);
        }
        return xwyhPostLoanStatusBos;
    }

    @Override
    public String getPartFileName(String partFileName) {
        return "xw_" + configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal()).get("xwyh_channelNo").toString() + partFileName;
    }

    @Override
    public Integer getCount(Date date) {
        return stageOrderService.countSuccessOrderByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StageOrder> stageOrders = stageOrderService.getSuccessOrderByLimit(date, begin, limit);
        stageOrderList.addAll(stageOrders);
    }
}
