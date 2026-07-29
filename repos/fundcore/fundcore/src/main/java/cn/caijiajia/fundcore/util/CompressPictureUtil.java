package cn.caijiajia.fundcore.util;

import cn.caijiajia.framework.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.codec.binary.Base64;
import org.springframework.util.Base64Utils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Slf4j
public class CompressPictureUtil {
    private static final Integer DEFAULT_MAX_METHOD_DEEP=30;
    private static final Integer INIT_COMPRESS=9;


    private final Integer MAX_METHOD_DEEP;
    public CompressPictureUtil(){
        MAX_METHOD_DEEP=DEFAULT_MAX_METHOD_DEEP;
    }
    public CompressPictureUtil(Integer maxMethodDeep){
        MAX_METHOD_DEEP=maxMethodDeep;
    }
    /**
     * 按指定大小压缩图片，压缩会降低分辨率，压缩后的图片一定小于目标图片大小
     *
     * @param sourcePic        源图片的BASE64
     * @param targetPicMaxSize 目标图片大小 eg: 2*1024*1024 表示大小为2MB
     * @return BASE64 返回占用内存小的图片的BASE64
     * @throws IOException
     */


    public String compressPicByQuality(String sourcePic, Integer targetPicMaxSize,Integer offer) throws IOException {
        try {
            byte[] bytes = Base64Utils.decodeFromString(sourcePic);
            if(bytes.length>targetPicMaxSize){
                return Base64.encodeBase64String(compressPicByScale(bytes,INIT_COMPRESS,targetPicMaxSize,offer));
            }else {
                return sourcePic;
            }
        } catch (IOException e) {
            log.warn("压缩图片异常",e);
            throw e;
        }
    }
    public byte[]  compressPicByQuality(byte[] bytes, Integer targetPicMaxSize,Integer offer) throws IOException {
        try {
            if(bytes.length>targetPicMaxSize){
                return compressPicByScale(bytes,INIT_COMPRESS,targetPicMaxSize,offer);
            }else {
                return bytes;
            }
        } catch (IOException e) {
            log.warn("压缩图片异常",e);
            throw e;
        }
    }

    /**
     * @param source           源图片的byte数组
     * @param scale            压缩的比例
     * @param targetPicMaxSize 目标图片大小
     * @return BASE64 返回占用内存小的图片的BASE64
     * @throws IOException
     */
    public byte[] compressPicByScale(byte[] source, Integer scale, Integer targetPicMaxSize,Integer offer) throws IOException {
        Integer number=0;
        try{
            while (number<MAX_METHOD_DEEP){
                number++;
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                BufferedImage read = ImageIO.read(new ByteArrayInputStream(source));
                BufferedImage bufferedImage = Thumbnails.of(read)
                        .scale(scale * 0.1)
                        .asBufferedImage();
                ImageIO.write(bufferedImage, "jpg", byteArrayOutputStream);
                byte[] target = byteArrayOutputStream.toByteArray();
                log.info("scale是:" + scale);
                if (target.length > targetPicMaxSize) {
                    if(scale>10){
                        scale=INIT_COMPRESS;
                    }
                    source=target;
                    scale--;
                }else {
                    if(offer>0&&(targetPicMaxSize-target.length)>offer&&scale!=INIT_COMPRESS){
                        scale=INIT_COMPRESS;
                    }else {
                        return target;
                    }
                }
            }
            throw new CjjServerException(1001,"循环次数过多,number="+number);
        } catch (IOException e) {
            log.warn("压缩图片异常",e);
            throw e;
        }
    }


    public  byte[] compressPicByQuality(byte[] sourcePic, Integer targetPicMaxSize, String picSuffix) throws IOException {

        if (sourcePic != null && sourcePic.length < targetPicMaxSize) {
            return sourcePic;
        }

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try(ByteArrayInputStream inputStream = new ByteArrayInputStream(sourcePic)) {
            Thumbnails.of(inputStream)
                    .scale(1f)
                    .outputFormat(picSuffix)
                    .toOutputStream(byteArrayOutputStream);

            // 不用使用 jdk自带的 ImageIO 类来写输出文件，对真实是png的图片，输出成jpg图片时，
            // 当前使用的是open-jdk时直接抛异常，在 oracle jdk中生成的图片打开后是全黑的
            byte[] target = byteArrayOutputStream.toByteArray();
            if (target.length > targetPicMaxSize) {
                return compressPicByScale(target, 9, targetPicMaxSize, picSuffix);
            }
            return target;
        } catch (IOException e) {
            log.warn("压缩图片异常", e);
            throw e;
        } finally {
            byteArrayOutputStream.close();
        }
    }

    private  byte[] compressPicByScale(byte[] source, Integer scale, Integer targetPicMaxSize, String picSuffix) throws IOException {
        if (scale <= 0) {
            return source;
        }
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(source)) {
            Thumbnails.of(inputStream)
                    .scale(scale * 0.1)
                    .outputFormat(picSuffix)
                    .toOutputStream(outStream);

            byte[] target = outStream.toByteArray();
            log.info("scale是:" + scale);
            if (target.length > targetPicMaxSize) {
                log.info("当前大小是:" + target.length);
                // 传入source，在原始的source进行压缩，不传入target更精准
                return compressPicByScale(target, scale - 1, targetPicMaxSize, picSuffix);
            }
            return target;
        } catch (IOException e) {
            log.warn("压缩图片异常", e);
            throw e;
        } finally {
            outStream.close();
        }
    }
}
