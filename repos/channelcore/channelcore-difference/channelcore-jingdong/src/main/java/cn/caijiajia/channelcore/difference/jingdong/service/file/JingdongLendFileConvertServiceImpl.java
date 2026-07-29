package cn.caijiajia.channelcore.difference.jingdong.service.file;

import cn.caijiajia.channelcore.enums.TradeFileTypeEnum;
import cn.caijiajia.channelcore.service.difference.file.IFileConvertService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

/**
 * <pre>
 * 京东借款对账文件字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/26
 */
@Service
public class JingdongLendFileConvertServiceImpl implements IFileConvertService {
    /**
     * 借款金额
     */
    private static final String LEN_AMT = "len_amt";

    @Override
    public String channel() {
        return RouteName_Code;
    }

    @Override
    public String fileType() {
        return TradeFileTypeEnum.LEND.getFileType();
    }

    @Override
    public String convert(String fileColumn, String fileColumnValue) {
        if (LEN_AMT.equals(fileColumn)) {
            int lendAmt = Integer.parseInt(fileColumnValue);
            DecimalFormat df = new DecimalFormat("#.0000");
            double amt = new BigDecimal(lendAmt).divide(new BigDecimal(100), 2, RoundingMode.DOWN).doubleValue();
            return df.format(amt);
        }
        return fileColumnValue;
    }

    @Override
    public Map<String, Object> convert(Map<String, Object> filedMap) {
        filedMap.put("end_flg","end");
        return filedMap;
    }

    @Override
    public String convertHeader(Map<String, Object> fileHeader) {
        return null;
    }
}
