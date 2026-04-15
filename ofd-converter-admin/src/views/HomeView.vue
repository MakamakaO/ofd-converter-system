<template>
  <div class="space-y-6">
    <PageIntro
      eyebrow="OFD Converter"
      title="OFD 文档转换系统"
      description="面向本科毕业设计展示的前端初始化骨架，支持多格式双向转换、批量转换与任务管理，并为后续登录、上传、任务调度、管理员后台联调预留标准页面结构。"
    >
      <template #extra>
        <div class="flex flex-wrap gap-3">
          <router-link to="/tasks" class="rounded-2xl bg-blue-600 px-5 py-3 text-sm font-semibold text-white shadow-lg shadow-blue-600/20 transition hover:bg-blue-700">
            查看任务管理
          </router-link>
          <router-link to="/files" class="rounded-2xl border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-700 transition hover:border-blue-300 hover:text-blue-600">
            进入文件模块
          </router-link>
        </div>
      </template>
    </PageIntro>

    <section class="grid gap-6 xl:grid-cols-[1.3fr_0.9fr]">
      <div class="grid gap-6 md:grid-cols-2 xl:grid-cols-3">
        <FeatureCard title="多格式双向转换" description="预留 OFD 与 PDF、Word、Excel、PNG、JPG 等格式的双向转换入口，后续可直接接入转换接口。">
          <template #icon><FormatIcon /></template>
        </FeatureCard>
        <FeatureCard title="批量转换任务" description="前端布局已经为批量上传、批量任务提交和任务状态展示预留清晰的页面导航与主内容区域。">
          <template #icon><BatchIcon /></template>
        </FeatureCard>
        <FeatureCard title="任务管理与记录" description="任务页、记录页、管理员监控页均已预留，方便后续直接与后端任务状态、历史记录和系统日志联调。">
          <template #icon><TaskIcon /></template>
        </FeatureCard>
      </div>

      <div class="glass-card overflow-hidden">
        <div class="bg-[linear-gradient(135deg,#1d4ed8_0%,#0f172a_100%)] p-6 text-white">
          <p class="text-sm font-semibold uppercase tracking-[0.28em] text-blue-100">Project Dashboard</p>
          <h3 class="mt-3 text-2xl font-bold">毕业设计展示级前端骨架</h3>
          <p class="mt-3 text-sm leading-7 text-blue-100">
            当前初始化聚焦可展示性与扩展性，后续只需接入登录、文件上传、转换任务和管理员接口即可进入联调阶段。
          </p>
        </div>
        <div class="grid gap-4 p-6 sm:grid-cols-2">
          <div class="rounded-2xl bg-slate-50 p-5">
            <p class="text-sm text-slate-500">预留业务页面</p>
            <p class="mt-2 text-3xl font-bold text-slate-900">9</p>
          </div>
          <div class="rounded-2xl bg-slate-50 p-5">
            <p class="text-sm text-slate-500">核心初始化模块</p>
            <p class="mt-2 text-3xl font-bold text-slate-900">Router / Pinia / Axios</p>
          </div>
          <div class="rounded-2xl bg-slate-50 p-5">
            <p class="text-sm text-slate-500">样式方案</p>
            <p class="mt-2 text-3xl font-bold text-slate-900">Tailwind CSS</p>
          </div>
          <div class="rounded-2xl bg-slate-50 p-5">
            <p class="text-sm text-slate-500">开发代理</p>
            <p class="mt-2 text-3xl font-bold text-slate-900">/api → 8080</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import FeatureCard from '../components/FeatureCard.vue'
import PageIntro from '../components/PageIntro.vue'

const FormatIcon = {
  template: '<svg viewBox="0 0 24 24" fill="none" class="h-6 w-6"><path d="M8 7h8M8 12h8M8 17h5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/><path d="M5 4h14v16H5z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/></svg>',
}
const BatchIcon = {
  template: '<svg viewBox="0 0 24 24" fill="none" class="h-6 w-6"><rect x="4" y="5" width="7" height="6" rx="1.5" stroke="currentColor" stroke-width="1.8"/><rect x="13" y="5" width="7" height="6" rx="1.5" stroke="currentColor" stroke-width="1.8"/><rect x="4" y="13" width="7" height="6" rx="1.5" stroke="currentColor" stroke-width="1.8"/><path d="M13 16h7" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>',
}
const TaskIcon = {
  template: '<svg viewBox="0 0 24 24" fill="none" class="h-6 w-6"><path d="M9 6h11M9 12h11M9 18h11M4 6h.01M4 12h.01M4 18h.01" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>',
}
</script>
