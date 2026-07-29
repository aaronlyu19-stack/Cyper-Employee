package cn.caijiajia.fundcore.service.fundcore.reconciliation.parser;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service
public class CommonFindReconFile implements IFindReconFile {
    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Override
    public String findReconFile(String dateStr, String type) {
        try {
            // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
            String fileName = assembFileName(dateStr, type);
            String fileContent = downFilefromS3(fileName);
            return fileContent;
        } catch (Exception e) {
            log.warn("对账文件获取失败", e);
            throw new CjjServerException(e);
        }
    }

    @Override
    public List<T> parseFile(String fileStr, Class T) {
        return null;
    }

    public String assembFileName(String dateStr, String type) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(type).append("/");
        fileNameBuilder.append(dateStr);
        // S3对账文件路径
        return fileNameBuilder.toString();
    }

    public String getChartName() {
        return Charset.defaultCharset().name();
    }

    public String downFilefromS3(String fileName) {
        return s3FileTransferService.downloadString(fileName, getChartName());
    }

    public <T> List<T> parseFileStr(String fileStr, Class<T> clazz) {
        List<T> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (!Strings.isNullOrEmpty(str)) {
                        String[] context = str.split("\\|");
                        T t = ArrayMappingParse.arrayMappingBeanV2(context, clazz);
                        list.add(t);
                    }
                }
            }
        }
        list.removeAll(Collections.singleton(null));
        return list;
    }

}
