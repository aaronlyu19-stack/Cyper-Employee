package cn.sunline.cls.own.batch.dataRecon.zyxf.s1000;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.query.ReconInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsFileInfo;
import cn.sunline.cls.param.enums.FileReconEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;

/**
 *
 * @author moruihai
 *
 */
@Service
public class ZYXFCheckFilegwSuccess{
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@Autowired
	private ReconInquirer reconInquirer;

	private static String FILE_PROCEES_S = "S";

	public boolean needProcessFile(ClsFileInfo ClsFileInfo){
		if(ClsFileInfo == null){
			return false;
		}
		if(FileReconEnum.ZYXFBANK.getInterfaceId().equals(ClsFileInfo.getInterfaseId())
				&& FILE_PROCEES_S.equals(ClsFileInfo.getProcessFlag())){
			return false;
		}
		return true;
	}
	

	public ClsFileInfo queryFileInfo(FileReconEnum fileReconEnum){
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		logger.info("发起job的bizDate,{}",bizDate);
		return reconInquirer.findFileInfoByBizDateAndInterfaceId(bizDate, fileReconEnum.getInterfaceId());

	}

	public void save(ClsFileInfo clsFileInfo){
		clsFileInfo.setProcessFlag(FILE_PROCEES_S);
		reconInquirer.saveFileInfo(clsFileInfo);
	}
}
