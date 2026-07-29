package cn.caijiajia.fundcore.service.converter;

import cn.caijiajia.fundcore.bo.filetransform.FileContext;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import com.google.common.base.Splitter;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.assertj.core.util.Strings;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 文件上传转换
 * Created by huangshimin on 2020-12-21.
 */
@Service
public class FileContextConverter {

    private static final String SPLIT_SYMBOL = "--";

    private static final String KEY_EXECDTS = "date";

    private static final String FILE_TYPE_LIST = "fileTypeList";

    private static final String ASSET_ID_LIST = "assetIdList";

    private static final String ORDER_NO_LIST = "orderNoList";

    private static final String ORDER_STATUS = "orderStatus";

    private static final String LIMIT_COUNT = "limitCount";


    public FileContext resolveContext(String source) {
        FileContext fileContext = FileContext.builder().build();
        List<String> dataStr = Splitter.on(SPLIT_SYMBOL).splitToList(source);
        dataStr.stream().filter(s -> !Strings.isNullOrEmpty(s))
                .forEach(s -> {
                    List<String> strings = Splitter.on("=").splitToList(s);
                    String key = strings.get(0).trim();
                    String value = strings.size() > 1 ? strings.get(1).trim() : null;
                    switch (key) {
                        case KEY_EXECDTS:
                            fileContext.setFileDts(covertDate(value));
                            break;
                        case FILE_TYPE_LIST:
                            fileContext.setFileGenTypeEnums(covertFileType(value));
                            break;
                        case ASSET_ID_LIST:
                            fileContext.setAssetIdList(covertAssetId(value));
                            break;
                        case ORDER_NO_LIST:
                            fileContext.setOrderNoList(Splitter.on(",").splitToList(value));
                            break;
                        case ORDER_STATUS:
                            fileContext.setOrderStatus(value);
                            break;
                        case LIMIT_COUNT:
                            fileContext.setLimitCount(Integer.valueOf(value));
                            break;
                        default:
                    }

                });

        if (CollectionUtils.isEmpty(fileContext.getFileDts())) {
            fileContext.setFileDts(Lists.newArrayList(LocalDate.now().minusDays(1)));
        }
        return fileContext;
    }

    /**
     * 转换assetId
     * @param value
     * @return
     */
    private List<String> covertAssetId(String value) {
        return Splitter.on(",").splitToList(value);
    }

    /**
     * 转换文件类型
     * @param fileList
     * @return
     */
    private List<FileGenTypeEnum> covertFileType(String fileList) {
        List<String> strings = Splitter.on(",").splitToList(fileList);
        List<FileGenTypeEnum> fileTypeList = new ArrayList<>();
        for (String value : strings) {
            FileGenTypeEnum fileEnum = FileGenTypeEnum.getEnum(value);
            fileTypeList.add(fileEnum);
        }
        return fileTypeList;
    }

    /**
     * 转换日期
     * @param dateFormatStr
     * @return
     */
    private List<LocalDate> covertDate(String dateFormatStr) {
        if (dateFormatStr.contains(":")) {
            // 日期区间 20201212-20210101
            List<String> strs = Splitter.on(":").splitToList(dateFormatStr);
            LocalDate startDt = LocalDate.parse(strs.get(0), DateTimeFormatter.ofPattern("yyyyMMdd"));
            LocalDate endDt = LocalDate.parse(strs.get(1), DateTimeFormatter.ofPattern("yyyyMMdd"));
            if (startDt.isAfter(endDt)) {
                LocalDate tmp = startDt;
                startDt = endDt;
                endDt = tmp;
            }
            List<LocalDate> dates = Lists.newArrayList();
            for (LocalDate idx = startDt; !idx.isAfter(endDt); idx = idx.plusDays(1)) {
                dates.add(idx);
            }
            return dates;
        } else if (dateFormatStr.contains(",")) {
            // 多个日期 20201212,2020123,20201214
            List<String> strs = Splitter.on(",").splitToList(dateFormatStr);
            return strs.stream().map(str -> LocalDate.parse(str, DateTimeFormatter.ofPattern("yyyyMMdd"))).collect(toList());
        } else {
            // 单个日期 20201212
            return Lists.newArrayList(LocalDate.parse(dateFormatStr, DateTimeFormatter.ofPattern("yyyyMMdd")));
        }
    }
}
