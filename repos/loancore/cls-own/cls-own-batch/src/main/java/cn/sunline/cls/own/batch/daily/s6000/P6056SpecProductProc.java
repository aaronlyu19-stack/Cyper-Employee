package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;
import cn.sunline.cls.own.batch.daily.SpecialProductProcessCommonService;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
/**
 * 特殊产品免息处理
 * -->在宽限期内没还款，将减免利息放入到当期利息ctd_int及sche_int中，并将调整利息致为0
 * -->全部是特殊的处理，不再放在公共的入账处理中，直接在此类中处理
 * @author yuyang
 */
public class P6056SpecProductProc implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {

	@Autowired
	private SpecialProductProcessCommonService specialProductProcessCommonService;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = null;
		List<Long> procBillNos = null;
		//备用金
		specialProductProcessCommonService.processImprest(infos, billNos, procBillNos);
		//免息券
		specialProductProcessCommonService.processFreeCoupon(infos, billNos, procBillNos);
		p6000EntityUtil.flushEntity();
		return line;
	}


}
