package cn.caijiajia.channelcore.openapi.service.dxm.file;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.service.EncryptDecryptService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.util.dxm.DxmKeyUtil;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.hutool.crypto.KeyUtil;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.bouncycastle.util.encoders.Hex;
import org.jolokia.util.Base64Util;
import org.mockito.internal.util.io.IOUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2023/8/11 17:31
 */
@Service
@Slf4j
public class DxmFileUtil {

    public static final SecureRandom RANDOM = new SecureRandom();

    public static final String TMP_PATH ="/tmp/DXM";

    @Autowired
    private EncryptDecryptService encryptDecryptService;

    public static String wipeFileSuffix(String fileName) {
        int i = fileName.indexOf(46);
        return i > 0 ? fileName.substring(0, i) : fileName;
    }

    public static String replaceFileSuffix(String fileName, String suffix) {
        return wipeFileSuffix(fileName) + suffix;
    }

    public static boolean mkdir(File dir) {
        return dir.exists() || dir.mkdirs();
    }

    /**
     * 压缩文件
     * @param tarFile
     * @param files
     */
    public static void tar(File tarFile, Collection<File> files) {
        mkdir(tarFile.getParentFile());
        TarArchiveOutputStream tar = null;

        try {
            tar = new TarArchiveOutputStream(new GzipCompressorOutputStream(new BufferedOutputStream(new FileOutputStream(tarFile))));
            Iterator<File> var3 = files.iterator();

            while(var3.hasNext()) {
                File file = var3.next();
                FileInputStream in = null;

                try {
                    TarArchiveEntry tarEntry = new TarArchiveEntry(file.getName());
                    tarEntry.setSize(file.length());
                    tar.putArchiveEntry(tarEntry);
                    in = new FileInputStream(file);
                    copy(in, tar);
                } finally {
                    tar.closeArchiveEntry();
                    close(in);
                }
            }
        } catch (IOException var16) {
            throw new ServiceException(String.format("压缩文件%s失败%s", tarFile, var16.getMessage()));
        } finally {
            close(tar);
        }

    }

    public static byte[] digest(String algorithm, File file) {
        try {
            InputStream input = new BufferedInputStream(new FileInputStream(file));
            MessageDigest digest = getDigest(algorithm);
            update(digest, input);
            return digest.digest();
        } catch (IOException var3) {
            throw new IllegalArgumentException(var3);
        }
    }

    private static void update(MessageDigest digest, InputStream input) {
        int len = 1024;
        byte[] buffer = new byte[len];

        try {
            for(int read = input.read(buffer, 0, len); read > -1; read = input.read(buffer, 0, len)) {
                digest.update(buffer, 0, read);
            }
        } catch (IOException var8) {
            throw new IllegalStateException(var8);
        } finally {
            close(input);
        }

    }

    private static MessageDigest getDigest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static long copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[4096];

        long count;
        int n;
        for(count = 0L; -1 != (n = input.read(buffer)); count += (long)n) {
            output.write(buffer, 0, n);
        }

        return count;
    }

    public static void close(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException var2) {
            }
        }

    }

    public void encryptFile(String type,String targetFileName,List<String> fileNames,String suffix) {
        EncryptDecryptConfigWithBLOBs encryptDecryptConfig = encryptDecryptService.loadEncryptDecryptConfig(SystemConstant.DXM_ROUTENAME, ParamTypeEnum.REQUEST.name());
        String tmpFilePath = TMP_PATH+"/"+type;
        String targetFilePath = TMP_PATH+"/"+type+"/"+targetFileName;

        File tmpFile = new File(targetFilePath);
        try {
            tmpFile.mkdirs();

            // 生成aes的随机密钥
            Object symmetricalKeySize = JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.symmetricalKeySize");
            Key aesKey = KeyUtil.generateKey(encryptDecryptConfig.getEncryptType(), (int) symmetricalKeySize);

            //对称加密
            Cipher symCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());

            //生成 aes加密 IV
            int blockSize = symCipher.getBlockSize();
            byte[] bytes = new byte[blockSize];
            RANDOM.nextBytes(bytes);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(bytes);

            symCipher.init(Cipher.ENCRYPT_MODE, aesKey, ivParameterSpec);
            for (String fileName : fileNames) {
                File  sourceFile = new File(tmpFilePath, fileName);
                if(!sourceFile.exists()){
                    sourceFile.createNewFile();
                }
                FileInputStream in = null;
                FileOutputStream out = null;
                CipherOutputStream cos = null;
                try {
                    in = new FileInputStream(sourceFile);
                    out = new FileOutputStream(new File(targetFilePath, fileName));
                    cos = new CipherOutputStream(out, symCipher);
                    copy(in, cos);
                }finally {
                    if(Objects.nonNull(cos)){
                        close(cos);
                    }
                    if(Objects.nonNull(out)){
                        close(out);
                    }
                    if(Objects.nonNull(in)){
                        close(in);
                    }
                    FileUtils.deleteQuietly(sourceFile);
                }
            }

            PublicKey publicKey = DxmKeyUtil.toPublicKey(encryptDecryptConfig.getEncryptKeyAlgorithm(), Base64Util.decode(encryptDecryptConfig.getOuterPuk()));

            //非对称加密
            Cipher asymCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptKeyAlgorithm());
            asymCipher.init(Cipher.ENCRYPT_MODE, publicKey);

            //rsa加密key
            byte[] keyBytes = asymCipher.doFinal(Base64Util.encode(aesKey.getEncoded()).getBytes(Charset.forName(encryptDecryptConfig.getEncoding())));
            String key = Base64Util.encode(keyBytes);

            //rsa加密iv
            byte[] saltBytes = asymCipher.doFinal(Base64Util.encode(ivParameterSpec.getIV()).getBytes(encryptDecryptConfig.getEncoding()));
            String salt = Base64Util.encode(saltBytes);

            //生成签名
            StringBuilder builder = new StringBuilder();
            builder.append(key);
            builder.append(salt);
            Iterator signIterator = new TreeSet(fileNames).iterator();
            while (signIterator.hasNext()){
                String fileName = (String)signIterator.next();
                File file = new File(targetFilePath, fileName);
                builder.append(Base64Util.encode(digest("SHA-256", file)));
            }
            PrivateKey privateKey = DxmKeyUtil.toPrivateKey(encryptDecryptConfig.getSignType(), Base64Util.decode(encryptDecryptConfig.getInnerPrk()));
            Signature signature = Signature.getInstance(encryptDecryptConfig.getSignAlgorithm());
            signature.initSign(privateKey);
            signature.update(builder.toString().getBytes(Charset.forName(encryptDecryptConfig.getSignEncoding())));
            String sign = Base64Util.encode(signature.sign());

            // 创建 key 文件
            createKeyFile(targetFilePath,key,salt,sign);

            // 打包文件
            pack(targetFilePath,tmpFilePath,targetFileName + suffix,"key",fileNames);

        }catch (Exception e){
            throw new ServiceException("DXM文件加密打包失败："+e.getMessage());
        }finally {
            FileUtils.deleteQuietly(tmpFile);
        }

    }

    /**
     * 打包文件
     * @param fromDir
     * @param toDir
     * @param tarFileName
     * @param keyFileName
     * @param fileNames
     */
    public void pack(String fromDir, String toDir, String tarFileName, String keyFileName, List<String> fileNames) {
        File tarFile = new File(toDir, tarFileName);
        List<File> files = new ArrayList<>(fileNames.size() + 1);
        Iterator<String> var8 = fileNames.iterator();

        while(var8.hasNext()) {
            String fileName = var8.next();
            files.add(new File(fromDir, fileName));
        }
        files.add(new File(fromDir, keyFileName));
        /**
         * 打包文件夹
         */
        tar(tarFile, files);
        /**
         * 创建 MD5 文件
         */
        create(tarFile);

    }

    public void create(File file) {
        File integrityFile = this.getIntegrityFile(file);
        byte[] digest = digest("MD5", file);
        String encode = Hex.toHexString(digest);
        try {
            FileUtils.write(integrityFile, encode,"UTF-8");
        } catch (Exception e) {
            FileUtils.deleteQuietly(file);
            throw new ServiceException(String.format("创建完整性校验文件%s失败%s", integrityFile, e.getMessage()));
        }
    }

    protected File getIntegrityFile(File file) {
        return new File(file.getParent(), replaceFileSuffix(file.getName(), ".md5"));
    }

    /**
     * 创建 key 文件
     * @param path
     * @param key
     * @param salt
     * @param sign
     * @throws IOException
     */
    private void createKeyFile(String path,String key,String salt,String sign) throws IOException {
        File keyFile = new File(path, "key");
        FileUtils.writeLines(keyFile, Arrays.asList(key,salt,sign));
    }

    public void uploadFile(String fromSource, String targetFileName, ReconFileConfig reconFileConfig,String suffix) {
        ////// SFTP 连接 ..
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ftpSupport.connectUsePrivateKeyV1(reconFileConfig.getUrl(), reconFileConfig.getPort(), reconFileConfig.getUserName(),
                    reconFileConfig.getUserPws());
            log.info("DXM 打开sftp成功！");
        } catch (RuntimeException e) {
            log.error("DXM 打开sftp异常", e);
        }

        FileInputStream stpPutInp = null;
        FileInputStream md5FtpPutInp = null;
        File file = new File(fromSource + "/" + targetFileName + suffix);
        File md5File = new File(fromSource + "/" + targetFileName + ".md5");
        try {
            log.info("DXM 开始上传文件,本地文件:{}/{}{}", fromSource, targetFileName, suffix);
            String ftpPath = reconFileConfig.getFileDirectory();
            //创建目录
            ftpSupport.mkdirs(ftpPath);

            stpPutInp = new FileInputStream(file);
            String dst = String.format("%s/%s", ftpPath, targetFileName + suffix);
            log.info("DXM file push ftpPath={},dst={}", ftpPath, dst);
            ftpSupport.put(stpPutInp, dst);
            log.info("DXM 上传文件成功 dst:{}", dst);

            md5FtpPutInp = new FileInputStream(md5File);
            String md5Dst = String.format("%s/%s", ftpPath, targetFileName + ".md5");
            log.info("DXM md5 file push ftpPath={},dst={}", ftpPath, md5Dst);
            ftpSupport.put(md5FtpPutInp, md5Dst);
            log.info("DXM 上传md5文件成功 dst:{}", md5Dst);

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("DXM 操作文件异常", e);
        } finally {
            try {
                if (stpPutInp != null) {
                    stpPutInp.close();
                }
                if (md5FtpPutInp != null) {
                    md5FtpPutInp.close();
                }
            } catch (IOException e) {
                log.error("关闭流异常", e);
            }
            FileUtils.deleteQuietly(file);
            FileUtils.deleteQuietly(md5File);
            ftpSupport.disconnect();
        }
    }

    /**
     * 解密文件方法
     * 该方法从指定位置读取加密文件，将其解密并验证签名，然后将解密后的文件保存到目标位置
     *
     * @param from 文件来源路径，指示加密文件的位置
     * @param target 文件目标路径，解密后的文件将保存在此位置
     * @param fileName 文件名，指定需要解密的文件
     */
    public void decryptFile(String from,String target,String fileName) {
        String  tmpFilePath = target+"/"+TMP_PATH;
        File tmpFile = new File(tmpFilePath);
        try {
            DxmFileContext context = new DxmFileContext();
            context.setCipherDir(tmpFile.getAbsolutePath());

            EncryptDecryptConfigWithBLOBs encryptDecryptConfig = encryptDecryptService.loadEncryptDecryptConfig(SystemConstant.DXM_ROUTENAME, ParamTypeEnum.REQUEST.name());

            List<String> fileNames = unpack(from, tmpFilePath, fileName);
            fileNames.remove("key");
            context.setFileNames(fileNames);

            readKeyFile(context);
            context.setSourceDir(target);
            context.setDigestAlgorithm("SHA-256");
            //文件验签
            if (BooleanUtils.isNotTrue(verifySign(encryptDecryptConfig, context))) {
                throw new ServiceException(String.format("验签失败%s",context.getFileNames()));
            }
            //解密文件内容
            decryptData(encryptDecryptConfig,context);
        }finally {
            FileUtils.deleteQuietly(tmpFile);
        }
    }


    /**
     * 解密文件内容
     * @param encryptDecryptConfig
     * @param context
     */
    private void decryptData(EncryptDecryptConfigWithBLOBs encryptDecryptConfig,DxmFileContext context){
        try {

            PrivateKey privateKey = DxmKeyUtil.toPrivateKey(encryptDecryptConfig.getEncryptKeyAlgorithm(), Base64Util.decode(encryptDecryptConfig.getInnerPrk()));

            //非对称加密
            Cipher asymCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptKeyAlgorithm());
            asymCipher.init(Cipher.DECRYPT_MODE, privateKey);

            //解密key
            byte[] keyBytes = asymCipher.doFinal(Base64Util.decode(context.getKey()));
            SecretKey key = KeyUtil.generateKey(encryptDecryptConfig.getEncryptAlgorithm(), Base64Util.decode(new String(keyBytes,StandardCharsets.UTF_8)));

            //解密iv
            byte[] saltBytes = asymCipher.doFinal(Base64Util.decode(context.getSalt()));
            IvParameterSpec ivParameterSpec = new IvParameterSpec(Base64Util.decode(new String(saltBytes,StandardCharsets.UTF_8)));

            //对称解密
            Cipher symCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            symCipher.init(Cipher.DECRYPT_MODE, key, ivParameterSpec);

            String cipherDir = context.getCipherDir();
            String sourceDir = context.getSourceDir();

            for (String fileName : context.getFileNames()) {
                InputStream in = null;
                OutputStream out = null;
                CipherInputStream cis = null;
                try {
                    in = new FileInputStream(new File(cipherDir, fileName));
                    out = new FileOutputStream(new File(sourceDir, fileName));
                    cis = new CipherInputStream(in, symCipher);
                    copy(cis, out);
                }finally {
                    IOUtil.close(cis);
                    IOUtil.close(out);
                    IOUtil.close(in);
                }
            }
        } catch (Exception e) {
            throw new ServiceException(String.format("解密文件内容失败，%s",e.getMessage()));
        }
    }


    /**
     * 文件验签
     * @param encryptDecryptConfig
     * @param context
     * @return
     */
    private Boolean verifySign(EncryptDecryptConfigWithBLOBs encryptDecryptConfig,DxmFileContext context){
        try {
            byte[] bytes = context.buildSignText().getBytes(StandardCharsets.UTF_8);
            PublicKey publicKey = DxmKeyUtil.toPublicKey(encryptDecryptConfig.getSignType(), Base64Util.decode(encryptDecryptConfig.getOuterPuk()));
            Signature signature = Signature.getInstance(encryptDecryptConfig.getSignAlgorithm());
            signature.initVerify(publicKey);
            signature.update(bytes);
            return signature.verify(Base64Util.decode(context.getSign()));
        } catch (Exception e) {
            throw new ServiceException(String.format("文件验签失败%s",e.getMessage()));
        }
    }


    /**
     * 读取key文件
     * @param context
     */
    private void readKeyFile(DxmFileContext context) {
        File keyFile = new File(context.getCipherDir(), "key");
        List<String> lines = readLines(keyFile);
        int size = lines.size();
        if (size >= 3) {
            context.setKey(lines.get(0));
            context.setSalt(lines.get(1));
            context.setSign(lines.get(2));
            if (size > 3) {
                context.setAlg(lines.get(3));
            }

        } else {
            throw new ServiceException(String.format("key文件%s内容错误",keyFile));
        }
    }

    private static List<String> readLines(File file) {
        try {
            return FileUtils.readLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ServiceException(String.format("读取文件%s失败，%s",file,e.getMessage()));
        }
    }


    /**
     * 解压验证文件
     * @param file
     */
    private void verify(File file){
        File integrityFile = this.getIntegrityFile(file);
        if (!integrityFile.exists()) {
            throw new ServiceException(String.format("完整性校验文件%s不存在", integrityFile));
        } else {
            String expect;
            try {
                expect = FileUtils.readFileToString(integrityFile, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new ServiceException(String.format("文件%s读取失败",file));
            }
            if (expect != null && !"".equals(expect)) {
                byte[] digest = digest("MD5", file);
                String actual = Hex.toHexString(digest);
                if (!expect.equalsIgnoreCase(actual)) {
                    throw new ServiceException(String.format("文件%s完整性校验失败, 预期: %s, 实际: %s", file, expect, actual));
                }
            } else {
                throw new ServiceException("完整性校验文件内容为空");
            }
        }
    }

    /**
     * 解压文件
     * @param fromDir
     * @param toDir
     * @param fileName
     * @return
     */
    private List<String> unpack(String fromDir, String toDir, String fileName) {
        try {
            File tarFile = new File(fromDir, fileName);
            verify(tarFile);
            unTar(tarFile, toDir);
            String[] list = (new File(toDir)).list();
            if (list == null) {
                throw new ServiceException(String.format("%s未解压出文件",tarFile));
            } else {
                List<String> fileNames = new ArrayList(list.length);
                Collections.addAll(fileNames, list);
                return fileNames;
            }
        }finally {
            FileUtils.deleteQuietly(new File(fromDir));
        }
    }

    /**
     * 执行解压
     * @param tarFile
     * @param targetDir
     */
    private static void unTar(File tarFile, String targetDir) {
        mkdir(new File(targetDir));
        TarArchiveInputStream tar = null;
        try {
            tar = new TarArchiveInputStream(new GzipCompressorInputStream(new BufferedInputStream(new FileInputStream(tarFile))));

            for(TarArchiveEntry entry = tar.getNextTarEntry(); entry != null; entry = tar.getNextTarEntry()) {
                File file = new File(targetDir, entry.getName());
                FileOutputStream fos = null;

                try {
                    fos = new FileOutputStream(file);
                    copy(tar, fos);
                } finally {
                    close(fos);
                }
            }
        } catch (IOException e) {
            throw new ServiceException(String.format("解压文件%s失败，%s",tarFile,e.getMessage()));
        } finally {
            close(tar);
        }

    }
}
