package cn.sunline.cls.base.service.comm;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.common.GrayUtilService;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.BillNoGenerate;
import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 开户公共
 * 
 * @author Lisy
 * @date 2017年5月8日
 * @version 1.0
 */
@Component
public class SetupService {
	public Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private BillNoGenerate billNoGenerate;
	@Autowired
	private ContractManager contractManager;


	@Autowired
	private UnifiedParameterFacility facility;

	@Autowired
	private ContrInquirer contrInquirer;

	@Autowired
	private GrayUtilService grayUtilService;

	/**
	 * 创建合同
	 * 
	 * @param req 提现请求
	 * @param cust 客户
	 * @param info info
	 * @param isTrial isTrial
	 */
	public void saveContr(TFDSetupWithdrawReq req, LoanInfo info, boolean isTrial) {
		try {
			ProductGroup productGroup = info.getProductGroup();

			ClsLoanAcct contr = new ClsLoanAcct();

			contr.setProductGroupCd(productGroup.productGroupCd);
			contr.setContrPrin(BigDecimal.ZERO);
			contr.setSetupDate(info.getProcessDate());

			contr.setNextStmtDate(null);
			contr.setLastStmtDate(null);

			contr.setPurposeConfirmDate(null);
			contr.setPurposeConfirmResult(null);
			contr.setPurposeConfirmMemo(null);

			if (!isTrial) {
				contr.setOrg(KC.threadLocal.getCurrentOrg());
				if (KC.string.isBlank(req.getContrNo())) {
					if(grayUtilService.isGray(req.getCustInfo().getUid(),GrayUtilService.CONTRACT_NO_GRAY)){
						req.setContrNo(billNoGenerate.genContrNoV1(productGroup.productGroupCd));
					}else {
						req.setContrNo(billNoGenerate.genContrNo(productGroup.productGroupCd));
					}
				}
				if (KC.string.isBlank(req.getApplyNo())) {
					req.setApplyNo(req.getContrNo());
				}
				contr.setLoanAcctNo(req.getContrNo());
				contr.setApplyNo(req.getApplyNo());
				contr.setBlockCode("");
				
				contr.setApplyDate(req.getApplyDate());

				contr.setIsValid(Indicator.Y);

				// 合作方编号，暂时设置为合作方机构编码，以后细化为类似资金方，担保方等
				contr.setCustSource(req.getChannel());
				
				contr.setChannel(req.getChannel());
				contr.setUid(req.getCustInfo().getUid());
				// 冗余custId为uid
				contr.setCustId(contr.getUid());
				contr.setProductGroupType(productGroup.productGroupType.name());
				contr.setDefaultTerm(req.getDefaultTerm() == null ? 1 : req.getDefaultTerm());
				String uid = contr.getUid();
				contractManager.updateContrStmtDay(contr, productGroup.productGroupType, uid);
				
				em.persist(contr);
			}

			info.setContr(contr);

		} catch (Exception e) {
			logger.error("创建合同异常", e);
			RespCode.E_999.exception("创建合同异常");
		}
	}


	/**
	 * 还享花产品不用重复开户，其他的产品需开户
	 * @param req 请求
	 * @param info 信息
	 */
	public void saveContr(TFDSetupWithdrawReq req, LoanInfo info) {
		String uid = req.getCustInfo().getUid();
		String productGroupCd = req.getProductGroupCd();
		ClsLoanAcct existedLoanAcct = existedLoanAcct(uid, productGroupCd);
		if (existedLoanAcct == null) {
			saveContr(req, info, false);
			logger.debug("合同已生成");
		} else {
			info.setContr(existedLoanAcct);
			logger.info("uid[{}],productGroupCd[{}]合同已存在", uid, productGroupCd);
		}

	}

	/**
	 * 是否需要开户
	 * @param uid
	 * @param productGroupCd
	 * @return
	 */
	private ClsLoanAcct existedLoanAcct(String uid, String productGroupCd) {
		// 是否是账期制
		boolean stmtFlag = isStmtProductGroup(productGroupCd);
		if (stmtFlag) {
			// 查询账单制产品组代码
			return contrInquirer.loadContractByUid(uid);
		}
		return null;
	}

	/**
	 * 是否是账期制产品组
	 * @param productGroupCd
	 * @return
	 */
	private boolean isStmtProductGroup(String productGroupCd) {
		// 获取所有账期制产品组
		List<String> allStmtProductGroupCds = queryProductGroupCds();
		return allStmtProductGroupCds.contains(productGroupCd);
	}

	/**
	 * 查询账单制产品组的编码列表。
	 * 该方法不接受任何参数。
	 *
	 * @return 返回一个包含账单制产品组编码的字符串列表。如果找不到任何账单制产品组，则返回空列表。
	 */
	private List<String> queryProductGroupCds() {
		// 获取账单制productGroup
		Map<String, ProductGroup> productGroupMap = facility.retrieveParameterObject(ProductGroup.class);
		if (productGroupMap == null) {
			return Lists.newArrayList();
		}
		return productGroupMap.values().stream()
				.filter(productGroup -> ProductGroupType.Z.equals(productGroup.getProductGroupType()))
				.map(ProductGroup::getProductGroupCd)
				.collect(Collectors.toList());
	}
}
