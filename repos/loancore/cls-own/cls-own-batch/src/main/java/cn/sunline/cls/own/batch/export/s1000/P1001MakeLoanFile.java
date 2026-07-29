package cn.sunline.cls.own.batch.export.s1000;

import static cn.sunline.cls.base.facility.constants.Constants.PRODUCT_CD_SPLIT;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.export.s1000.items.LoanExpItem;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;

/**
 * 催收卸数文件 - 借据
 * @author chenpengyu 13526652680
 * 2017年6月9日 上午11:10:23
 */
public class P1001MakeLoanFile implements ItemProcessor<I1000OverDueInfo, I1000OverDueInfo> {
	
	@Autowired
	private UnifiedParameterFacility facility;
	
	@Override
	public I1000OverDueInfo process(I1000OverDueInfo line) throws Exception {
		I1000OverDueInfo info = line;
		
		ClsLoan loan = info.getLoan();
		
		LoanExpItem item = new LoanExpItem();
		
		ProductGroup pdGroup = facility.retrieveParameterObject(loan.getProductGroupCd(), ProductGroup.class);
		Product pd = facility.retrieveParameterObject(loan.getProductCd(), Product.class);
		ProductSub pdSub = facility.retrieveParameterObject(loan.getProductSubCd(), ProductSub.class);
		
		item.setBillNo(loan.getBillNo());
		item.setCustId(loan.getCustId().toString());
		item.setContrNo(loan.getLoanAcctNo());
		
		item.setProductGroupCd(pdGroup.productGroupCd+","+pdGroup.productGroupName);
		item.setProductCd(pd.productCd+","+pd.productName);
		item.setProductSubCd(loan.getProductSubCd().substring(loan.getProductSubCd().indexOf(PRODUCT_CD_SPLIT) +1, loan.getProductSubCd().length())+","+pdSub.productSubName);
		
//		item.setProductGroupCd(loan.getProductGroupCd());
//		item.setProductCd(loan.getProductCd());
//		item.setProductSubCd(loan.getProductSubCd().substring(loan.getProductSubCd().indexOf(Constants.PRODUCT_CD_SPLIT) +1, loan.getProductSubCd().length()));
		
		item.setLoanTerm(loan.getLoanTerm());
		item.setLoanPrin(loan.getLoanPrin());
		item.setRepayMethod(loan.getRepayMethod().toString());
		item.setTermNo(loan.getTermNo());
		item.setPaidOutTermNo(loan.getPaidOutTermNo());
		item.setCurrBal(loan.getXfrOutPrin().add(loan.getOverDueAmt()));
		item.setOverDueDate(loan.getOverDueDate());
		item.setOverDueDays(KC.date.daysBetween(loan.getOverDueDate(), info.getBatchDate()) +1);
		item.setOverDueTerm(loan.getOverDueTerm());
		item.setOverDueAmt(loan.getOverDueAmt());
		item.setPaidAmt(loan.getPaidAmt());
		item.setLoanStatus(loan.getLoanStatus().toString());
		item.setAgeCd(loan.getAgeCd());
		item.setBlockCode(loan.getBlockCode());
		item.setSetupDate(loan.getSetupDate());
		item.setExpireDate(loan.getExpireDate());
		item.setLastRepayDate(loan.getLastRepayDate());
		item.setPaidOutDate(loan.getPaidOutDate());
		item.setFiveTier(loan.getFiveTier().toString());
		item.setFiveTierAuto(loan.getFiveTierAuto().toString());
		item.setFiveTierManual(loan.getFiveTierManual().toString());
		item.setOwningBranch(loan.getOwningBranch());
//		item.setOwningBranchName();  TODO
//		item.setOwningBranchPath();  TODO
		item.setCollectReason(loan.getCollectReason() == null ? null : loan.getCollectReason().toString());
		item.setCollectBegDate(loan.getCollectBegDate());
		item.setCollectEndDate(loan.getCollectEndDate());
		item.setCollectCnt(loan.getCollectCnt());

		// 新增-20170727
		item.setOverDuePrin(loan.getOverDuePrin());
		item.setOverDueInt(loan.getOverDueInt());
		item.setOverDueFee(loan.getOverDueFee());
		item.setOverDuePen(loan.getOverDuePen());
		item.setOverDueComp(loan.getOverDueComp());
		item.setOverDueMulct(loan.getOverDueMulctFee());
		item.setOverDueLate(loan.getOverDueLateFee());
		
		info.setLoanItem(item);
		
		return info;
	}

}



