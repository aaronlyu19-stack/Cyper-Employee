<#include "layout.ftl">

<head>
  <script src="/channelcore/static/js/pdf.min.js"></script>
  <script src="/channelcore/static/js/pdf.worker.min.js"></script>
  <style>
    .page-container {
      /*margin: 30px;*/
      display: flex;
      justify-content: center;
      width: 100%;
      height: 600px;
    }
    canvas {
      display: block; /* 避免 canvas 之间有间隙 */
    }
  </style>
</head>

<body>
  <div id="pdf-container"></div>

  <script>
    const container = document.getElementById("pdf-container");

    async function loadAllPages(pdfUrl) {
      // 加载 PDF
      const pdf = await pdfjsLib.getDocument(pdfUrl).promise;

      // 遍历所有页面
      for (let pageNumber = 1; pageNumber <= pdf.numPages; pageNumber++) {
        // 获取页面
        const page = await pdf.getPage(pageNumber);

        // 创建页面容器和 Canvas
        const pageDiv = document.createElement("div");
        pageDiv.className = "page-container";
        const canvas = document.createElement("canvas");
        const context = canvas.getContext("2d");

        // 设置 Canvas 尺寸
        const viewport = page.getViewport({ scale: 1.0 });
        canvas.height = viewport.height;
        canvas.width = viewport.width;

        // 渲染到 Canvas
        await page.render({
          canvasContext: context,
          viewport: viewport
        }).promise;

        // 添加到页面
        pageDiv.appendChild(canvas);
        container.appendChild(pageDiv);
      }
    }

    // 调用函数
    loadAllPages("data:application/pdf;base64,${contractContent}").catch(console.error);
  </script>
</body>

<@page />
