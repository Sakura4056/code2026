<template>
  <div>

    <div class="card" style="line-height: 30px; margin-bottom: 10px">
      <div style="margin-bottom: 20px; font-size: 24px">乐乐做毕设</div>
      <div>大家好！我是 <a href="https://space.bilibili.com/402779077">乐乐</a>，接下来我会从0开始学习做一套完整的毕设Web项目。</div>
      <div>技术栈：SpringBoot3 + Vue3 + MySQL，前后端分离</div>
      <div>目标是让自己学会做一套完整的前后端分离的项目，<b>自己的毕设自己做！</b></div>
    </div>

    <div class="card">
      本套毕设 <b style="color: red">完全独立学习~</b> 努力奋斗！<b style="color: red">加油！</b> 支持一波！
    </div>

  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
})
</script>