package cn.sunline.cls.base.surface.impl.common;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.stereotype.Service;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.common.SelectDataBaseSourceSurface;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFee;

/**
 * 获取选择框数据源接口实现
 *
 */
@Service
public class SelectDataSourceBaseSurfaceImpl implements SelectDataBaseSourceSurface{
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QClsTerm qClsTerm = QClsTerm.clsTerm;
	QClsTermFee qClsTermFee = QClsTermFee.clsTermFee;
	


	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.common.SelectDataBaseSourceSurface#getTermSelectMapData(java.lang.String)
	 */
	@Override
	public Map<String,String> getTermSelectMapData(String billNo) {
		Map<String,String> map = new LinkedHashMap<String,String>();
		List<ClsTerm> termList = new JPAQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo)).orderBy(qClsTerm.termNo.asc()).fetch();
		
		for (int i = 0; i < termList.size(); i++) {
			ClsTerm term = termList.get(i);
			
			if(term.getTermNo() == 0) {  //不允许调第0期
				continue;
			}
			
			if(term.getTermStatus().isOverDue()) {  //逾期 可以调账
				map.put(term.getTermNo()+"", term.getTermNo()+"");
			}
			
			if(term.getTermStatus().isEnd()) {  // 是结清 && (是最后一期  || 下一期是逾期)  可以调账
				
				if(i+1 == termList.size()) {
					map.put(term.getTermNo()+"", term.getTermNo()+"");
				} else if(!termList.get(i+1).getTermStatus().isEnd()) {
					map.put(term.getTermNo()+"", term.getTermNo()+"");
				}
			}
		}
		
		return map;
	}
	

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.common.SelectDataBaseSourceSurface#getCodeSelectMapData(java.lang.String)
	 */
	@Override
	public Map<String,String> getCodeSelectMapData(String billNo) {
		Map<String,String> map = new LinkedHashMap<String,String>();
		List<ClsTermFee> fetchList = new JPAQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
										.where(qClsTermFee.billNo.eq(billNo)).orderBy(qClsTermFee.termNo.asc()).fetch();
		for (ClsTermFee ctf : fetchList) {
			if(map.containsKey(ctf.getLoanFeeCd())){
				return map;
			}
			map.put(ctf.getLoanFeeCd(),ctf.getLoanFeeName());
		}
		return map;
	}
	
}
