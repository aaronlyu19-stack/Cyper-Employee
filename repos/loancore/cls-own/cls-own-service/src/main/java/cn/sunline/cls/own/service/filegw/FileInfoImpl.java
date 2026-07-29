package cn.sunline.cls.own.service.filegw;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.filegw.spi.IFileBizProcess;
import cn.sunline.cls.infrastructure.server.repos.RClsFileInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsFileInfo;
import cn.sunline.cls.infrastructure.shared.model.QClsFileInfo;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.service.SystemStatusService;

/**
 * 文件交互成功进行信息保存
 * 
 * @author gaomeiling
 *
 */
@Service
public class FileInfoImpl implements IFileBizProcess {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsFileInfo rClsFileInfo;
	private QClsFileInfo qClsFileInfo = QClsFileInfo.clsFileInfo;
	@Autowired
    private SystemStatusService systemStatusService;

	@Override
	public RespCode process(FileGwNotifyReq req) {
		if (null == req) {
			return new RespCode(false, "400", "FileGwNotifyReq请求体为空");
		}
		logger.info("------------大地保险文件交互信息保存------------当前机构号：{}", KC.threadLocal.getCurrentOrg());
		if(StringUtils.isBlank(KC.threadLocal.getCurrentOrg())){
			KC.threadLocal.setCurrentOrg(Constants.ORG);
		}
		Date bizDate = systemStatusService.getSystemStatus().getBizDate();
		logger.info("------------大地保险文件交互信息保存------------当前业务时间：{}", bizDate);
		ClsFileInfo findFileinfo = new JPAQueryFactory(em).selectFrom(qClsFileInfo)
				.where(qClsFileInfo.bizDate.eq(bizDate), qClsFileInfo.interfaseId.eq(req.getInterfaceId()))
				.fetchFirst();
		if (null == findFileinfo) {
			findFileinfo = new ClsFileInfo();
		}
		//机构号
		findFileinfo.setOrg(KC.threadLocal.getCurrentOrg());
		//业务日期
		findFileinfo.setBizDate(bizDate);
		//接口id
		findFileinfo.setInterfaseId(req.getInterfaceId());
		//文件路径：如果是单文件是绝对路径，如果是多文件是目录（目前为止每日只传一个文件）
		findFileinfo.setFilePath(req.getResultPath());
		//如果存在多文件的话，保存文件名称详情list
		Map<String, Object> extField = req.getExtField();
		if (CollectionUtils.isEmpty(extField) == false) {
			List<String> fileList = (List<String>) extField.get("filegwFileNames");
			if (CollectionUtils.isEmpty(fileList) == false) {
				StringBuffer fileNames = new StringBuffer();
				for (String fileName : fileList) {
					fileNames.append(fileName + ",");
				}
				String asStr = fileNames.toString();
				findFileinfo.setFileName(asStr);
			}
		}
		rClsFileInfo.save(findFileinfo);
		return RespCode.SUCCESS;
	}

}
