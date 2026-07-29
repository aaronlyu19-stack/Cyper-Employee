package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.reconciliation.common.constants.ErrorResponseEnum;
import io.micrometer.core.instrument.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;

@Slf4j
public class FileUtil {
    public static void exportFile(String fileName, String content, String suffix, HttpServletResponse response) {
        // 设置默认文件名为当前时间：年月日时分秒
        if (StringUtils.isEmpty(fileName)) {
            fileName = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());
        }
        // 设置response头信息
        response.reset();
        response.setContentType("application/octet-stream");
        try {
            response.setHeader("Content-disposition", "attachment; filename="
                    + new String(fileName.getBytes("UTF-8"), "ISO-8859-1") + suffix);
        } catch (UnsupportedEncodingException e1) {
            throw new CjjClientException(e1);
        }

        try {
            //将文件输出
            OutputStream outputStream = response.getOutputStream();
            outputStream.write(content.getBytes("UTF-8"));
            outputStream.flush();
            outputStream.close();
        } catch (Exception e) {
            throw new CjjClientException(e);
        }
    }

    public static String importFile(MultipartFile file) {
        StringBuilder sb = new StringBuilder();
        try(InputStream is = file.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String tempStr = "";
            while((tempStr = br.readLine()) != null) {
                sb.append(tempStr);
            }
        } catch (Exception e) {
            log.warn("导入异常：", e);
            throw new CjjClientException(ErrorResponseEnum.DOWNLOAD_FAILED_EMPTY_FOLDER.getCode(),
                    ErrorResponseEnum.DOWNLOAD_FAILED_EMPTY_FOLDER.getMsgTemplate());
        }
        return sb.toString();
    }


    public static void exportFile(String fileName, InputStream in, HttpServletResponse response) {
        // 设置默认文件名为当前时间：年月日时分秒
        if (StringUtils.isEmpty(fileName)) {
            fileName = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());
        }
        // 设置response头信息
        response.reset();
        response.setContentType("application/octet-stream");
        try {
            response.setHeader("Content-Disposition", "attachment; filename=" + "\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");
        } catch (UnsupportedEncodingException e1) {
            throw new CjjClientException(e1);
        }

        try {
            //将文件输出
            OutputStream outputStream = response.getOutputStream();
            BufferedInputStream br = new BufferedInputStream(in);
            byte[] buf = new byte[1024];
            int len = 0;
            while((len = br.read(buf)) > 0) {
                outputStream.write(buf, 0, len);
            }
            br.close();
            outputStream.close();
        } catch (Exception e) {
            throw new CjjClientException(e);
        }
    }

    public static void exportFile(String fileName, HttpServletResponse response) {
        // 设置默认文件名为当前时间：年月日时分秒
        if (StringUtils.isEmpty(fileName)) {
            fileName = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());
        }
        // 设置response头信息
        response.setContentType("application/octet-stream");
        try {
            response.setHeader("Content-Disposition", "attachment; filename=" + "\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");
        } catch (UnsupportedEncodingException e1) {
            throw new CjjClientException(e1);
        }
    }

    public static void responseResult(HttpServletResponse response, String json) {
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer=null;
        try {
            writer=response.getWriter();
            writer.write(json);
            writer.flush();
        } catch (IOException ex) {
            throw new CjjClientException(ex);
        }finally {
            if(writer!=null) {
                writer.close();
            }
        }
    }
}
