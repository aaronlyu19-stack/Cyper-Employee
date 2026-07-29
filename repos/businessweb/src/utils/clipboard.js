// import ShuheAPI from '@shuhejs/shuheapi';

import { showToast } from './toast';

/**
 * 复制文本内容到粘贴板
 * @param {string} text 待复制的文本
 * @param {string?} message 复制成功后的提示消息
 */
export const copy = (text, message) => {
  // const { isApp } = ShuheAPI.detectEnv();

  // if (isApp) {
  //   // App中优先使用原生方法
  //   ShuheAPI.openModule({
  //     name: 'pasteBoardAndJump',
  //     params: {
  //       pasteText: text,
  //       toastText: message,
  //     },
  //   });
  // } else {
  // 浏览器新增的安全复制方法，优先使用，但有兼容性问题
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(text).then(
      (success) => {
        if (message) {
          showToast(message);
        }
      },
      (error) => {
        /* clipboard write failed */
        // navigator失败回调兼容
        const input = document.createElement('textarea');
        document.body.appendChild(input);
        try {
          input.value = text;
          input.select();
          document.execCommand('copy');
          if (message) {
            showToast(message);
          }
        } catch (e) {
          console.log('document.execCommand复制卡号失败-1:', e);
        } finally {
          input.remove();
        }
      },
    );
  } else {
    console.log('使用document.execCommand复制卡号');
    // document.execCommand非标准，已废弃，作为兼容的备选方案
    const input = document.createElement('textarea');
    document.body.appendChild(input);

    try {
      input.value = text;
      input.select();
      document.execCommand('copy');

      if (message) {
        showToast(message);
      }
    } catch (e) {
      console.log('document.execCommand复制卡号失败:', e);
    } finally {
      input.remove();
    }
  }
  // }
};
