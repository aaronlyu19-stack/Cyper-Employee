package cn.sunline.cls.own.surface.loanManage;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.own.surface.api.loanManage.IBlockCodeSurface;
import cn.sunline.cls.own.surface.api.loanManage.protocol.BlockCodeReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.BlockCodeResp;
import cn.sunline.cls.own.surface.api.loanManage.protocol.item.BlockCodeItem;
import cn.sunline.cls.param.def.BlockCode;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;

/**
 * 锁定码维护
 *
 * @author chenpengyu 13526652680
 * 2017年7月11日 下午2:11:54
 */
@Service
@Transactional
public class BlockCodeSurface implements IBlockCodeSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private SystemStatusService globalManagementService;
	@Autowired
	private ParameterFacility parameterFacility;

	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;

	private QClsLoan qClsLoan = QClsLoan.clsLoan;
	private QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;


	@Override
	public Map<String, String> getBlockCodeTrans() {
		Map<String, String> map = new HashMap<String, String>();

		Map<String, BlockCode> blockCodeMap = parameterFacility.retrieveParameterObject(BlockCode.class);
		if (blockCodeMap != null && !blockCodeMap.isEmpty()) {
			for (BlockCode blockCode : blockCodeMap.values()) {
				map.put(blockCode.blockCode, blockCode.description);
			}
		}

		return map;
	}

	@Override
	public PageInfo<BlockCodeResp> queryList(BlockCodeReq req, PageInfo<BlockCodeResp> pageInfo) {
		logger.debug("锁定码查询数据开始...");
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoan.paidOutDate.isNull()).and(qClsLoan.loanAcctNo.eq(qClsContract.loanAcctNo));

		if (StringUtils.isNotBlank(req.getContrNo())) {
			bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(req.getContrNo())));
		}
		if (StringUtils.isNotBlank(req.getBillNo())) {
			bb.and(qClsLoan.billNo.like(BaseQueryUtils.like(req.getBillNo())));
		}
		return QueryDslJpaBuilder.getBuilder(em)
				.selectFrom(qClsLoan, qClsContract)
				.where(bb)
				.fetchPage(pageInfo, new IResultMapper<Tuple, BlockCodeResp>() {
					@Override
					public BlockCodeResp mapper(Tuple resource) {
						BlockCodeResp blockCodeResp = new BlockCodeResp();
						//逾期天数
						Date busDate = globalManagementService.getSystemStatus().getBizDate();
						ClsLoan clsLoan = resource.get(qClsLoan);
						if (clsLoan.getOverDueDate() != null) {
							blockCodeResp.setOverDatetime(KC.date.daysBetween(clsLoan.getOverDueDate(), busDate));
						} else {
							blockCodeResp.setOverDatetime(0);
						}
						blockCodeResp.setClsContract(resource.get(qClsContract));
						blockCodeResp.setClsLoan(resource.get(qClsLoan));
						return blockCodeResp;
					}
				});
	}

	/**
	 * 缓存内容
	 * 借据号 合同号
	 * 所有锁定码
	 * 合同上锁定码 借据上锁定码
	 */
	@Override
	public Model modifyForm(Model model, String billNo) {

		ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());

		//缓存所有锁定码 过滤掉0-9的账龄锁定码
		Map<String, String> allBlockMap = this.getAllBlockMap();
		//得到借据上除账龄以外的锁定码
		Map<String, String> loanSelectMap = this.getSelectMap(loan.getBlockCode());
		//得到合同上除账龄以外的锁定码
		Map<String, String> contrSelectMap = this.getSelectMap(contr.getBlockCode());

		Map<String, BlockCode> blockCodeMap = parameterFacility.retrieveParameterObject(BlockCode.class);
		model.addAttribute("blockCodeMap", KC.json.serializerNoNull(blockCodeMap));
		model.addAttribute("billNo", loan.getBillNo());
		model.addAttribute("contrNo", contr.getLoanAcctNo());

		model.addAttribute("allBlockMap", KC.json.serializerNoNull(allBlockMap));
		model.addAttribute("loanSelectMap", KC.json.serializerNoNull(loanSelectMap));
		model.addAttribute("contrSelectMap", KC.json.serializerNoNull(contrSelectMap));

		return model;
	}

	private Map<String, String> getAllBlockMap() {
		Map<String, String> map = new HashMap<String, String>();

		Map<String, BlockCode> blockCodeMap = parameterFacility.retrieveParameterObject(BlockCode.class);

		if (blockCodeMap != null && !blockCodeMap.isEmpty()) {
			for (BlockCode blockCode : blockCodeMap.values()) {
				if (!Constants.FILTER_AGECD.contains(blockCode.blockCode)) {
					map.put(blockCode.blockCode, blockCode.description);
				}
			}
		}

		return map;
	}

	private Map<String, String> getSelectMap(String blockCode) {
		Map<String, String> map = new HashMap<String, String>();

		if (StringUtils.isNotBlank(blockCode)) {
			char[] chars = blockCode.toCharArray();
			for (char c : chars) {
				if (!Constants.FILTER_AGECD.contains(String.valueOf(c))) {
					map.put(String.valueOf(c), "");
				}
			}
		}

		return map;
	}


	@Override
	public void saveCode(BlockCodeItem item) {

		ClsLoan loan = loanInquirer.findLoanByBillNo(item.getBillNo());
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(item.getContrNo());

		logger.info("锁定码维护,修改人:[{}],合同号:[{}],原合同锁定码:[{}],借据号:[{}],原借据号锁定码:[{}].",
				KC.threadLocal.getUserName(), contr.getLoanAcctNo(), contr.getBlockCode(), loan.getBillNo(), loan.getBlockCode());

		loan.setBlockCode(this.dealCode(loan.getBlockCode(), item.getLoanSelectData()));
		contr.setBlockCode(this.dealCode(contr.getBlockCode(), item.getContrSelectData()));

		em.merge(loan);
		em.merge(contr);

		logger.info("锁定码维护,修改人:[{}],合同号:[{}],现合同锁定码:[{}],借据号:[{}],现借据号锁定码:[{}].",
				KC.threadLocal.getUserName(), contr.getLoanAcctNo(), contr.getBlockCode(), loan.getBillNo(), loan.getBlockCode());
	}

	private String dealCode(String preBlockCode, String selectData) {

		if (StringUtils.isBlank(preBlockCode)) {
			if (StringUtils.isBlank(selectData)) {
				return null;
			} else {
				return selectData;
			}
		}

		String concatCode = new String();

		char[] chars = preBlockCode.toCharArray();
		for (char c : chars) {  //如果存在原账龄锁定码  先拼上去
			if (Constants.FILTER_AGECD.contains(String.valueOf(c))) {
				concatCode += c;
			}
		}

		return StringUtils.isBlank(concatCode) ? selectData : concatCode + selectData;
	}


}
