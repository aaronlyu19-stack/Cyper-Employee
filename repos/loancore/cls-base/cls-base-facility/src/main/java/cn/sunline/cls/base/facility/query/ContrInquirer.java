package cn.sunline.cls.base.facility.query;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.param.enums.ProductGroupType;

/**
 * 合同类通用查询
 *
 * @author liruilin
 * @see {@link cn.sunline.cls.base.facility.constants.ReadMe}
 */
@Service
public class ContrInquirer {

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private QClsLoanAcct qContr = QClsLoanAcct.clsLoanAcct;

	/**
	 * 按申请号查询合同
	 *
	 * @param applyNo
	 * @return
	 */
	public ClsLoanAcct findContrByApplyNo(String applyNo) {
		return new JPAQueryFactory(em).selectFrom(qContr).where(qContr.applyNo.eq(applyNo)).fetchOne();
	}

	/**
	 * 根据合同号查询合同
	 *
	 * @param contrNo
	 * @return
	 */
	public ClsLoanAcct findContrByContrNo(String contrNo) {
		return new JPAQueryFactory(em).selectFrom(qContr).where(qContr.loanAcctNo.eq(contrNo)).fetchFirst();
	}
	/**
	 * 按照主键查询合同表
	 * @param uid
	 * @return
	 */
	public ClsLoanAcct loadContractByUid(String uid) {
		return new JPAQueryFactory(em).selectFrom(qContr).where(qContr.uid.eq(uid).and(qContr.productGroupType.eq(ProductGroupType.Z.name()))).fetchFirst();
	}
	/**
	 * 根据合同号查询合同
	 *
	 * @param contrNo
	 * @return
	 */
	public List<ClsLoanAcct> findContrByContrNos(List<String> contrNos) {
		return new JPAQueryFactory(em).selectFrom(qContr).where(qContr.loanAcctNo.in(contrNos)).fetch();
	}
	/**
	 * 根据合同号查询合同
	 *
	 * @param contrNo
	 * @return
	 */
	public Map<String, ClsLoanAcct> findAcctByContrNos(List<String> contrNos) {
		List<ClsLoanAcct> accts = findContrByContrNos(contrNos);
		Map<String, ClsLoanAcct> map = new HashMap<>(KcNumberUtils.preventDilatation(contrNos.size()));
		for (ClsLoanAcct clsLoanAcct : accts) {
			map.put(clsLoanAcct.getLoanAcctNo(), clsLoanAcct);
		}
		return map;
	}
	
	/**
	 * 按照参数查询合同表
	 * @param parmMap
	 * @return
	 */
	public ClsLoanAcct loadContractByParam(Map<String, String> parmMap) {
		return new JPAQueryFactory(em).selectFrom(qContr).where(qContr.uid.eq(parmMap.get("uid")).and(qContr.productGroupType.eq(parmMap.get("product")))).fetchFirst();
	}

	/**
	 * 按照参数查询合同表
	 *
	 * @param uid              用户ID
	 * @param productGroupCds  产品组code
	 * @param productGroupType 产品组类型
	 * @return
	 */
	public List<ClsLoanAcct> findContracts(String uid, List<String> productGroupCds, ProductGroupType productGroupType) {
		BooleanBuilder booleanBuilder = new BooleanBuilder();
		booleanBuilder.and(qContr.uid.eq(uid));
		if (CollectionUtils.isNotEmpty(productGroupCds)) {
			booleanBuilder.and(qContr.productGroupCd.in(productGroupCds));
		}
		if (productGroupType != null) {
			booleanBuilder.and(qContr.productGroupType.eq(productGroupType.toString()));
		}
		return new JPAQueryFactory(em)
				.selectFrom(qContr)
				.where(booleanBuilder)
				.fetch();
	}
}
