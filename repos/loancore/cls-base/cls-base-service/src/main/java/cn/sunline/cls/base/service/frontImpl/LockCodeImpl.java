package cn.sunline.cls.base.service.frontImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.sunline.cls.base.service.api.frontInterfase.LockCodeInterfase;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAcct;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TermDealType;
import cn.sunline.common.StringUtils;
import cn.sunline.feignReq.LockCodeReq;
import cn.sunline.feignReq.LockCodeResp;
import cn.sunline.feignReq.LockCodeResultResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 页面锁定码操作实现
 * 
 * @author gaomeiling
 *
 */
@Service
public class LockCodeImpl implements LockCodeInterfase {
	Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private LoadService loadService;
	@Autowired
	private RClsTerm rClsTerm;
	@Autowired
	private RClsLoan rClsLoan;
	@Autowired
	private RClsLoanAcct rClsLoanAcct;
	@Autowired
	private PersonasFeignClient personasFeignClient;

	/**
	 * 锁定码操作加载期供
	 * 
	 * @param req
	 * @return
	 */
	@Override
	public LockCodeResultResp termQueryGroup(LockCodeReq req) {
		logger.info("查询该借据号下期供：", req.getBillNo());
		LockCodeResultResp lockCodeResultResp = new LockCodeResultResp();
		List<LockCodeResp> lockCodeList = new ArrayList<>();
		ClsLoan clsloan = loadService.retrieveLoan(null, req.getBillNo());
		if (null == clsloan) {
			return lockCodeResultResp;
		}
		List<ClsTerm> clstermList = loadService.findTermlistByBillNo(req.getBillNo());
		if (clstermList.size() > 0) {
			String lockCode = clsloan.getBlockCode();
			ClsLoanAcct loanAcct = loadService.loadContractByNo(clsloan.getLoanAcctNo());
			String contrLockCode = loanAcct.getBlockCode();
			for (ClsTerm clsTerm : clstermList) {
				LockCodeResp lockCodeResp = new LockCodeResp();
				// 借据号
				lockCodeResp.setBillNo(clsTerm.getBillNo());
				// 合同锁定码
				lockCodeResp.setContrLockCode(contrLockCode);
				// 借据锁定码
				lockCodeResp.setLockCode(lockCode);
				// 借据期供编号
				lockCodeResp.setTermId(clsTerm.getTermId());
				// 到期还款日
				lockCodeResp.setPmtDueDate(clsTerm.getPmtDueDate());
				// 应还担保费
				lockCodeResp.setSchdGuaranteeFee(clsTerm.getSchdGuaranteeFee());
				// 应还利息
				lockCodeResp.setSchdInt(clsTerm.getSchdInt());
				// 应还本金
				lockCodeResp.setSchdPrin(clsTerm.getSchdPrin());
				// 应还复利
				lockCodeResp.setSchdTotalComp(clsTerm.getSchdTotalComp());
				// 应还违约金
				lockCodeResp.setSchdTotalLateFee(clsTerm.getSchdTotalLateFee());
				// 应还罚息
				lockCodeResp.setSchdTotalPen(clsTerm.getSchdTotalPen());
				// 期数
				lockCodeResp.setTermNo(clsTerm.getTermNo());
				// 期供处理类型
				lockCodeResp.setTermDealType(clsTerm.getTermDealType());
				lockCodeList.add(lockCodeResp);
			}
			lockCodeResultResp.setBillNo(clsloan.getBillNo());
			lockCodeResultResp.setLoanAcctNo(clsloan.getLoanAcctNo());
			lockCodeResultResp.setTermList(lockCodeList);
		}
		lockCodeResultResp.setRespCode(RespCode.E_200.name());
		lockCodeResultResp.setRespDesc("期供查询成功");
		return lockCodeResultResp;
	}

	/**
	 * 列表展示
	 * 
	 * @param req
	 * @return
	 */
	@Override
	public List<LockCodeResultResp> listQueryGroup(LockCodeReq req) {
		List<LockCodeResultResp> loanList=new ArrayList<>();
		List<ClsLoan> loans=new ArrayList<>();
		ClsLoan loan = new ClsLoan();
		if (StringUtils.isNotBlank(req.getBillNo())) {
			loan = loadService.loadLoan(null, req.getBillNo());
			loans.add(loan);
		}else{
			if(StringUtils.isNotBlank(req.getLoanAcctNo())){
				loans = loadService.retrieveClsLoanByContrNo(req.getLoanAcctNo());
			}else{
				if(StringUtils.isNotBlank(req.getUid())){
					loans = loadService.retrieveClsLoanByUid(req.getUid());
				}else{
					UserApplyInfoReq userApplyInfoReq = new UserApplyInfoReq();
					List<String> uids = new ArrayList<>();
					if(StringUtils.isNotBlank(req.getCard())){
						userApplyInfoReq.setIdCard(req.getCard());
						List<UserApplyInfoResp> userApplyInfo = personasFeignClient.getUserApplyInfo(userApplyInfoReq);
						if(null!=userApplyInfo){
							if(userApplyInfo.size()>0){
								for (UserApplyInfoResp userApplyInfoResp : userApplyInfo) {
									uids.add(userApplyInfoResp.getUid());
								}
							}
						}
						loans = loadService.retrieveClsLoanByUids(uids);
					}else{
						if(StringUtils.isNotBlank(req.getPhone())){
							userApplyInfoReq.setMobile(req.getPhone());
							List<UserApplyInfoResp> userApplyInfo = personasFeignClient.getUserApplyInfo(userApplyInfoReq);
							if(null!=userApplyInfo){
								if(userApplyInfo.size()>0){
									for (UserApplyInfoResp userApplyInfoResp : userApplyInfo) {
										uids.add(userApplyInfoResp.getUid());
									}
								}
							}
							loans = loadService.retrieveClsLoanByUids(uids);
						}
					}
				}
				
			}
		}
		if(loans.size()>0){
			loanList = setLockCodeResultResp(loans);
		}
		return loanList;
	}

	/**
	 * 修改停息停费状态
	 * 
	 * @param req
	 * @return
	 */
	@Override
	public LockCodeResultResp editTermGroup(LockCodeReq req) {
		String termId = req.getTermId();
		logger.info("更新期供停息停费状态，期供号：", termId);
		LockCodeResultResp resp = new LockCodeResultResp();
		if (StringUtils.isBlank(termId)) {
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("期供号为空");
			return resp;
		}
		ClsTerm clsTerm = loadService.findTermById(termId);
		if (null == clsTerm) {
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("期供号有误");
			return resp;
		}
		clsTerm.setTermDealType(TermDealType.S);
		try {
			rClsTerm.save(clsTerm);
		} catch (Exception e) {
			e.printStackTrace();
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("更新停息停费状态失败");
			return resp;
		}
		resp.setRespCode(RespCode.E_200.name());
		resp.setRespDesc("更新停息停费状态成功");
		return resp;
	}

	/**
	 * 更新合同锁定码和借据锁定码
	 * 
	 * @param req
	 * @return
	 */
	@Override
	public LockCodeResultResp editLockCodeGroup(LockCodeReq req) {
		logger.info("更新合同锁定码和借据锁定码，合同锁定码:{},借据锁定码:{}", req.getContrLockCode(), req.getBillLockCode());
		LockCodeResultResp resp = new LockCodeResultResp();
		if (StringUtils.isNotBlank(req.getBillLockCode())) {
			String[] billLockCode = req.getBillLockCode().split(",");
			String billNo = billLockCode[0];
			ClsLoan clsLoan = loadService.retrieveLoan(null, billNo);
			if (null == clsLoan) {
				resp.setRespCode(RespCode.E_400.name());
				resp.setRespDesc("借据号有误，无法更新");
				return resp;
			}
			String billBlockCode = clsLoan.getBlockCode();
			billBlockCode = asLockCode(billLockCode, billNo, billBlockCode==null?"":billBlockCode);
			clsLoan.setBlockCode(billBlockCode);
			try {
				rClsLoan.save(clsLoan);
			} catch (Exception e) {
				e.printStackTrace();
				resp.setRespCode(RespCode.E_400.name());
				resp.setRespDesc("更新一条借据锁定码失败");
				return resp;
			}
		}
		if (StringUtils.isNotBlank(req.getContrLockCode())) {
			String[] contrLockCode = req.getContrLockCode().split(",");
			String contrNo = contrLockCode[0];
			ClsLoanAcct loanAcct = loadService.retrieveContr(null, contrNo);
			List<ClsLoan> clsLoanList = loadService.retrieveClsLoanByContrNo(contrNo);
			if (null == loanAcct) {
				resp.setRespCode(RespCode.E_400.name());
				resp.setRespDesc("合同号有误，无法更新合同表锁定码");
				return resp;
			}
			String contrBlockCode = loanAcct.getBlockCode();
			contrBlockCode = asLockCode(contrLockCode, contrNo, contrBlockCode==null?"":contrBlockCode);
			loanAcct.setBlockCode(contrBlockCode);
			try {
				rClsLoanAcct.save(loanAcct);
			} catch (Exception e) {
				e.printStackTrace();
				resp.setRespCode(RespCode.E_400.name());
				resp.setRespDesc("更新合同锁定码失败");
				return resp;
			}
			if (clsLoanList.size() <= 0) {
				resp.setRespCode(RespCode.E_400.name());
				resp.setRespDesc("合同号有误，无法更新借据表锁定码");
				return resp;
			}
			for (ClsLoan clsLoan : clsLoanList) {
				String billBlockCode = clsLoan.getBlockCode();
				billBlockCode = getConLockCode(contrLockCode, contrNo,billBlockCode==null?"":billBlockCode);
				clsLoan.setBlockCode(billBlockCode);
				try {
					rClsLoan.save(clsLoan);
				} catch (Exception e) {
					e.printStackTrace();
					resp.setRespCode(RespCode.E_400.name());
					resp.setRespDesc("更新一条借据锁定码失败");
					return resp;
				}
			}
		}
		resp.setRespCode(RespCode.E_200.name());
		resp.setRespDesc("更新合同锁定码和借据锁定码成功");
		return resp;
	}

	
	/**
	 * 获取合同锁定码
	 */
	private String getConLockCode(String[] array, String remove,String billBlockCode){
		List<String> lockCodeList = Arrays.asList(array);
		List<String> lockCodes = new ArrayList<String>(lockCodeList);
		String blockCode = "";
		lockCodes.remove(remove);
		for (String lockCode : lockCodes) {
			blockCode += lockCode;
		}
		return billBlockCode+blockCode;
	}
	/**
	 * 字符数组转list remove第一个元素（合同号或者借据号）
	 * 
	 * @param array
	 * @param remove
	 * @return
	 */
	public String asLockCode(String[] array, String remove, String blockCode) {
		List<String> lockCodeList = Arrays.asList(array);
		//  直接使用lockCodeList（并非uiti下的类而是Arrays类的静态内部类） remove的时候会报错
		List<String> lockCodes = new ArrayList<String>(lockCodeList);
		lockCodes.remove(remove);
		blockCode = containsCode(blockCode);
		for (String lockCode : lockCodes) {
			if (!blockCode.contains(lockCode)) {
				blockCode += lockCode;
			}
		}
		return blockCode;
	}
	public List<LockCodeResultResp> setLockCodeResultResp(List<ClsLoan> loans){
		List<LockCodeResultResp> respList =	new ArrayList<>();
		for (ClsLoan loan : loans) {
			LockCodeResultResp lockCodeResultResp = new LockCodeResultResp();
			UserApplyInfoReq userApplyInfoReq = new UserApplyInfoReq();
			userApplyInfoReq.setUid(loan.getUid());
			List<UserApplyInfoResp> userApplyInfo = personasFeignClient.getUserApplyInfo(userApplyInfoReq);
			if(null!=userApplyInfo && userApplyInfo.size()>0){
				UserApplyInfoResp userApplyInfoResp = userApplyInfo.get(0);
				if(null!=userApplyInfoResp){
					lockCodeResultResp.setCustName(userApplyInfoResp.getName());
				}
			}
			ClsLoanAcct loanAcct = loadService.loadContractByNo(loan.getLoanAcctNo());
			if(null!=loanAcct){
				lockCodeResultResp.setContrLockCode(loanAcct.getBlockCode());
			}
			lockCodeResultResp.setBillNo(loan.getBillNo());
			lockCodeResultResp.setLoanAcctNo(loan.getLoanAcctNo());
			lockCodeResultResp.setUid(loan.getUid());
			lockCodeResultResp.setLockCode(loan.getBlockCode());
			respList.add(lockCodeResultResp);
		}
		return respList;
	}
	
	/**
	 * 判断锁定码是否含有0-9，C
	 * @param blockCode
	 * @return
	 */
	private String containsCode(String blockCode){
		String[] strs = {"0","1","2","3","4","5","6","7","8","9","C"};
		String lockCode = "";
		List<String> list = Arrays.asList(strs);
		for(String code : list){
			if(blockCode.contains(code)){
				lockCode+=code;
			}
		}
		return lockCode;
	}
}
