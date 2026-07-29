import { useState } from 'react';

/**
 * @description: 判断是否是锁定人脸状态
 * @param {any} data
 * @return {boolean}
 */
export const isLockFace = (data: any) => {
  return Number(data?.code) === 10010;
};

interface ILockFaceModalButton {
  type: string;
  name: string;
  onClick: () => void;
}

interface ILockFaceModalConfig {
  content: string;
  buttons: ILockFaceModalButton[];
}

/**
 * @description: 锁定人脸弹窗hooks
 * @return {object}
 */
export const useLockFaceModal = () => {
  const [lockFaceModalVisible, setLockFaceModalVisible] =
    useState<boolean>(false);
  const [lockFaceModalConfig, setLockFaceModalConfig] =
    useState<ILockFaceModalConfig>({
      content: '您的账号异常已被锁定，请稍后重试。',
      buttons: [
        {
          type: 'primary',
          name: '我知道了',
          onClick: () => {
            setLockFaceModalVisible(false);
          },
        },
      ],
    });

  return {
    lockFaceModalVisible,
    setLockFaceModalVisible,
    lockFaceModalConfig,
    setLockFaceModalConfig,
  };
};
