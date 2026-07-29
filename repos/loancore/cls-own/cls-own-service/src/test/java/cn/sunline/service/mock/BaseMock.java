package cn.sunline.service.mock;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;

import java.io.File;
import java.util.Scanner;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/1/7.
 */
public class BaseMock {
    private Logger log = LoggerFactory.getLogger(getClass());

    /**
     * 加载资源文件
     * @param data
     * @return
     */
    protected String getData(Resource data) {
        try {
            File file = data.getFile();
            return this.jsonRead(file);
        } catch (Exception e) {
            log.warn("getData error", e);
        }
        return null;
    }

    /**
     * 读取文件类容为字符串
     *
     * @param file
     * @return
     */
    private String jsonRead(File file) {
        StringBuilder buffer = new StringBuilder();
        try (Scanner scanner = new Scanner(file, "utf-8")) {
            while (scanner.hasNextLine()) {
                buffer.append(scanner.nextLine());
            }
        } catch (Exception e) {
            log.warn("jsonRead error", e);
        }
        return buffer.toString();
    }
}
