package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QClsTermTag;

/**
 * 数据迁移  ClsTermTag
 * @author admin
 *
 */
public class PDtClsTermTag implements ItemProcessor<LineItem<CasSGrayscaleClsTermTag>, CasSGrayscaleClsTermTag> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;

	@Override
	public CasSGrayscaleClsTermTag process(LineItem<CasSGrayscaleClsTermTag> line) throws Exception {
		CasSGrayscaleClsTermTag casTermTag = line.getLineObject();
		logger.debug("ClsTermTag迁移，Trm_id --------------- " + casTermTag.getTrm_id());
		
		QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
		ClsTermTag clsTermTag = new JPAQueryFactory(clsEm).select(qClsTermTag).from(qClsTermTag).where(qClsTermTag.termId.eq(casTermTag.getTrm_id())).fetchOne();
		ClsTermTag termTag  = new ClsTermTag();
		if(null != clsTermTag){
			termTag = clsTermTag;
		}
		
		termTag.setTermId(casTermTag.getTrm_id());
		termTag.setBillNo(casTermTag.getBil_no());
		
		termTag.setProcessTagType(casTermTag.getPro_tag_typ());
		termTag.setProcessTagTime(casTermTag.getPro_tag_tme());
		termTag.setProcessTagContent(casTermTag.getPro_tag_cot());
		termTag.setHandleTagType(casTermTag.getHdl_tag_typ());
		termTag.setHandleTagTime(casTermTag.getHdl_tag_tme());
		termTag.setHandleTagContent(casTermTag.getHdl_tag_cot());
		
		termTag.setCreatedAt(casTermTag.getCrt_at());
		termTag.setCreatedBy("MIGRATION");
		termTag.setUpdatedAt(casTermTag.getUpd_at());
		termTag.setUpdatedBy("MIGRATION");
		
		clsEm.persist(termTag);

		return null;
	}
}
