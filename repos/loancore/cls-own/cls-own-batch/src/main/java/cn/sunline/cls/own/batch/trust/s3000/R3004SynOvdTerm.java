package cn.sunline.cls.own.batch.trust.s3000;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Value;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;

/**
 * 装载期供文件
 * 
 * @author yuyang
 */
public class R3004SynOvdTerm extends DBLargeReader<Long,  List<ClsTerm> > {
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Value("#{env['OrgCode']}")
	private String OrgCode;
	
	QClsTerm qClsTerm=QClsTerm.clsTerm;	


	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qClsTerm.id).from(qClsTerm).where(qClsTerm.ageCd.ne("0"));

	}

	@Override
	protected List<ClsTerm> loadItemByKey(Long key){
		return new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.id.eq(key)).fetch();
	}
}