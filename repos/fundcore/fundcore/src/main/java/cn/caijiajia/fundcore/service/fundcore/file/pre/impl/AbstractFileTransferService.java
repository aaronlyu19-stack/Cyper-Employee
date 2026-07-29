package cn.caijiajia.fundcore.service.fundcore.file.pre.impl;

import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.pre.IFileTransferPreService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.RecursiveAction;

/**
 * 文件传输列表模板类
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 11:32
 * @Version 1.0
 **/
@Slf4j
public abstract class AbstractFileTransferService implements IFileTransferPreService {

    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    /**
     * 查询待传输文件列表
     *
     * @param startDt
     */
    @Override
    public void prepareTransferFiles(Date startDt) {
        // 当前处理的资金方
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<FileTransferNode> ftBos = getTransferFiles(startDt);
        if (CollectionUtils.isNotEmpty(ftBos)) {
            log.info("待传输文件节点数量：{}", ftBos.size());
            new BizFlowCreator(ftBos, 0, ftBos.size() - 1, bank).compute();
        } else {
            log.info("无待上传文件");
        }
    }

    /**
     * 具体类实现获取传输文件列表，只需要实现该抽象方法就可以了
     *
     * @param startDt
     * @return
     */
    protected abstract List<FileTransferNode> getTransferFiles(Date startDt);


    /**
     * 粤财合同文件上传服务创建流程类
     *
     * @Author wangjingyuan
     * @Date 2019-04-26 15:32
     * @Version 1.0
     **/
    public class BizFlowCreator extends RecursiveAction {
        private static final long serialVersionUID = 4789620773834620008L;
        private final int THRESHOLD = 1;

        private List<FileTransferNode> bos;
        private int start;
        private int end;
        private String bank;

        BizFlowCreator(List<FileTransferNode> bos, int start, int end, String bank) {
            this.bos = bos;
            this.start = start;
            this.end = end;
            this.bank = bank;
        }

        @Override
        protected void compute() {
            if ((end - start + 1) <= THRESHOLD) {
                createBizFlowInternal();
            } else {
                int middle = (start + end) / 2;
                BizFlowCreator left = new BizFlowCreator(bos, start, middle, bank);
                BizFlowCreator right = new BizFlowCreator(bos, middle + 1, end, bank);
                left.fork();
                right.fork();
            }
        }

        /**
         * 创建拆分后的参数
         *
         * @return
         */
        protected void createBizFlowInternal() {
            FileTransferBo ftBo = FileTransferBo.builder().bank(bank).build();
            // 请求参数及处理过程中获取的参数
            int i = start;
            FileTransferNode current = null;
            while (i <= end) {
                FileTransferNode node = bos.get(i++);
                if (ftBo.getFirst() == null) {
                    ftBo.setFirst(node);
                } else {
                    current.setNext(node);
                }
                current = node;
            }
            createBizFlow(ftBo);
        }

        /**
         * 创建决策流并执行
         *
         * @param bo
         */
        private void createBizFlow(FileTransferBo bo) {
            String bizSerial = UUID.randomUUID().toString();
            String bsKey = configs.getContractUploadBsKey().get(bo.getBank());
            log.info("创建决策流：bizSerial-{}, bsKey-{}", bizSerial, bsKey);
            bizFlowFactory.runBizFlow(bo.getBank(), bsKey, bizSerial, Maps.newHashMap(), bo);
        }
    }
}