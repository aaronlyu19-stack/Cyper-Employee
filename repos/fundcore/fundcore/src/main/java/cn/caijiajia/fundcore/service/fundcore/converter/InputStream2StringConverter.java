package cn.caijiajia.fundcore.service.fundcore.converter;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
@Service
@Slf4j
public class InputStream2StringConverter implements Converter<InputStream, String> {
    @Override
    public String convert(InputStream source) {
        try (InputStream inputStream = source;
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "utf-8"))) {
            StringBuilder sb = new StringBuilder();
            String line = null;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            log.info("文件转换内容={} bank={}",sb,DbKeyThreadlocalStore.getBankThreadLocal());
            return sb.toString();
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE,"字符串转换错误");
        }
    }
}
