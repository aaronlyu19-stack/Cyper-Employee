/**
 * 域名文件检查脚本
 * 检查指定域名根目录下是否存在指定文件
 * 如果存在返回文件内容，不存在返回false
 */

const https = require('https');
const http = require('http');
const { URL } = require('url');

/**
 * 检查域名根目录下是否存在指定文件
 * @param {string} domain - 域名 (例如: https://example.com)
 * @param {string} fileName - 文件名 (例如: robots.txt)
 * @returns {Promise<string|false>} 文件内容或false
 */
async function checkFileOnDomain(domain, fileName) {
  return new Promise((resolve) => {
    let isResolved = false;

    // 设置全局超时，包括DNS解析和连接建立
    const globalTimeout = setTimeout(() => {
      if (!isResolved) {
        isResolved = true;
        console.error(`全局超时: ${domain}/${fileName}`);
        resolve(false);
      }
    }, 8000); // 8秒全局超时

    try {
      // 构建完整URL
      const fullUrl = `${domain.replace(/\/$/, '')}/${fileName}`;
      const urlObj = new URL(fullUrl);

      // 选择合适的模块 (http或https)
      const requestModule = urlObj.protocol === 'https:' ? https : http;

      console.log('\n', '检查文件', fullUrl);

      // 发送请求
      const req = requestModule.get(fullUrl, (res) => {
        let data = '';

        // 如果状态码为200，表示文件存在
        if (res.statusCode === 200) {
          res.on('data', (chunk) => {
            data += chunk;
          });

          res.on('end', () => {
            if (!isResolved) {
              isResolved = true;
              clearTimeout(globalTimeout);
              console.log(`${fullUrl} 文件内容:`, data);
              resolve(data);
            }
          });
        } else if (!isResolved) {
          // 文件不存在或其他错误
          isResolved = true;
          clearTimeout(globalTimeout);
          resolve(false);
        }
      });

      req.on('error', (error) => {
        if (!isResolved) {
          isResolved = true;
          clearTimeout(globalTimeout);
          console.error(`请求错误: ${error.message}`);
          resolve(false);
        }
      });

      // 设置请求超时
      req.setTimeout(5000, () => {
        if (!isResolved) {
          req.destroy();
          console.error(`请求超时: ${domain}/${fileName}`);
        }
      });
    } catch (error) {
      if (!isResolved) {
        isResolved = true;
        clearTimeout(globalTimeout);
        console.error(`URL解析错误: ${error.message}`);
        resolve(false);
      }
    }
  });
}

/**
 * 批量检查多个文件
 * @param {string} domain - 域名
 * @param {string[]} fileNames - 文件名数组
 * @returns {Promise<Object>} 文件检查结果对象
 */
async function checkMultipleFiles(domain, fileNames) {
  const results = {};

  for (const fileName of fileNames) {
    const result = await checkFileOnDomain(domain, fileName);
    results[`${domain}/${fileName}`] = result;
  }

  return results;
}

/**
 * 批量检查示例
 */
async function batchCheck(domains, files) {
  console.log(
    `\n正在批量检查域名 ${domains
      .map((domain) => `\n${domain}`)
      .join('')} \n \n根目录下的文件 ${files
      .map((file) => `\n${file}`)
      .join('')}`,
  );

  const results = [];
  for (const domain of domains) {
    const result = await checkMultipleFiles(domain, files);
    results.push({
      domain,
      result,
    });
  }

  console.log('\n检查结果:');
  for (const [fileName, content] of Object.entries(results)) {
    if (content !== false) {
      console.log(`✅ ${fileName}: 检测结果`, content);
    } else {
      console.log(`❌ ${fileName}: 检测结果不存在`);
    }
  }
}

// 导出函数
module.exports = {
  checkFileOnDomain,
  checkMultipleFiles,
};

// 如果直接运行此脚本，执行示例
if (require.main === module) {
  (async () => {
    // 需要检测的域名
    const domains = [
      'https://cherry-mall.jzhlkj.com',
      'https://hl-vip.assetwap.com',
      'https://shopshop.juzifenqi.com',
      'https://mall.juzifenqi.com',
      'https://lt-cherry-mall.jzhlkj.com.cn',
      'https://lt-hl-vip.jzhlkj.com.cn',
      'https://test1-shopshop.juzifenqi.com',
      'https://test1-mall.juzishuke.com',
    ];

    // 需要检测的文件
    const files = [
      'nnYAPAX3fP.txt',
      'bd_mapp_domaincer_30391811.txt',
      '8TMqx2CAWm.txt',
      'T2GMh6s1TX.txt',
    ];

    await batchCheck(domains, files);
  })();
}
