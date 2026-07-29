package cn.caijiajia.fundcore.service.fundcore.ext;

import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 获取文件网关扩展字段
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 19:59
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileGwExtService {

    private static final String IMAGE_FILE_NAME_FORMAT = "%s_%s_%s.JPG";

    private static final String IMAGE_FILE_PATH_FORMAT = "/income/upload/%s/%s/%s/%s";

    /**
     * 获取文件传输扩展信息
     *
     * @param orderNo
     * @param fileGenType
     * @return
     */
    public Map<String, String> getFileGwExt(String orderNo, FileGenTypeEnum fileGenType, Map<String, Object> extensions) {

        switch (fileGenType) {
            case IMAGEFILE:
                return getImageFileExt(orderNo, extensions);
            case LIVEPHOTO:
                return getLivePhotoExt(orderNo, extensions);
            default:
                log.warn("未实现的支持类型，请确认");
        }
        return null;
    }

    private Map<String, String> getImageFileExt(String orderNo, Map<String, Object> extensions) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        // 放款申请号
        Map<String, String> param = Maps.newHashMap();
        if (bank.equals(BankEnum.ZBANK.name())) {
            String bizSerial = (String) extensions.get(CommonConstant.FILE_TRANSFER_SERIAL);
            // 文件类型， 01-授信；02-用信；03-贷后
            String backFileName = String.format(IMAGE_FILE_NAME_FORMAT, bizSerial, "102", "01");
            String frontFileName = String.format(IMAGE_FILE_NAME_FORMAT, bizSerial, "101", "02");
            String livePhotoFileName = String.format(IMAGE_FILE_NAME_FORMAT, bizSerial, "103", "03");
            // 身份证背面文件名称及路径
            param.put(CommonConstant.ID_CARD_BACK_FILE_NAME, backFileName);
            param.put(CommonConstant.ID_CARD_BACK_FILE_PATH, String.format(IMAGE_FILE_PATH_FORMAT,
                    DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD), bizSerial, "102", backFileName));
            // 身份证正面文件名称及路径
            param.put(CommonConstant.ID_CARD_FRONT_FILE_NAME, frontFileName);
            param.put(CommonConstant.ID_CARD_FRONT_FILE_PATH, String.format(IMAGE_FILE_PATH_FORMAT,
                    DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD), bizSerial, "101", frontFileName));
            // 活体照片文件名称及路径
            param.put(CommonConstant.LIVE_PHOTO_FILE_NAME, livePhotoFileName);
            param.put(CommonConstant.LIVE_PHOTO_FILE_PATH, String.format(IMAGE_FILE_PATH_FORMAT,
                    DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD), bizSerial, "103", livePhotoFileName));
        }
        return param;
    }


    private Map<String, String> getLivePhotoExt(String orderNo, Map<String, Object> extensions) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        // 放款申请号
        Map<String, String> param = Maps.newHashMap();
        if (bank.equals(BankEnum.ZBANK.name())) {
            String bizSerial = (String) extensions.get(CommonConstant.FILE_TRANSFER_SERIAL);
            // 文件类型
            String livePhotoFileName = String.format(IMAGE_FILE_NAME_FORMAT, bizSerial, "106", "01");
            // 活体照片文件名称及路径
            param.put(CommonConstant.LIVE_PHOTO_FILE_NAME, livePhotoFileName);
            param.put(CommonConstant.LIVE_PHOTO_FILE_PATH, String.format(IMAGE_FILE_PATH_FORMAT,
                    DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD), bizSerial, "106", livePhotoFileName));
        }
        return param;
    }
}
