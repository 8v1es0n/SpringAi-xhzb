<template>
  <el-dialog
    v-model="dialogVisible"
    class="alarm-dialog"
    width="min(720px, calc(100vw - 32px))"
    :show-close="false"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    append-to-body
  >
    <template #header>
      <div class="alarm-header">
        <span class="header-icon">!</span>
        <span class="header-title">报警提醒</span>
        <span class="header-icon">!</span>
        <button class="header-close" aria-label="关闭报警" @click="close">×</button>
      </div>
    </template>

    <section class="alarm-content">
      <div class="hazard-strip" aria-label="报警持续提醒">
        <div class="hazard-label"><span class="pulse-dot"></span>异常数据持续报警，请及时处理</div>
      </div>

      <div class="alarm-details">
        <div class="detail-item"><span>接入位置</span><strong>{{ display(data.accessLocation) }}</strong></div>
        <div class="detail-item"><span>所属产品</span><strong>{{ display(data.productName) }}</strong></div>
        <div class="detail-item"><span>功能名称</span><strong>{{ display(data.functionName) }}</strong></div>
        <div class="detail-item value-item"><span>异常数据值</span><strong>{{ display(data.dataValue) }}</strong></div>
        <div class="detail-item description-item"><span>设备位置描述</span><strong>{{ display(data.deviceDescription) }}</strong></div>
      </div>

      <div class="alarm-note"><span class="note-mark">!</span>请尽快前往现场核实，处理完成后手动关闭此提醒。</div>
    </section>

    <template #footer>
      <div class="alarm-actions">
        <el-button class="dismiss-button" @click="close">关闭提醒</el-button>
        <el-button type="danger" class="view-button" @click="emit('handleSubmit')">查看报警</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue';

const props = defineProps({
  visible: { type: Boolean, default: false },
  data: { type: Object, default: () => ({}) },
});
const emit = defineEmits(['handleClose', 'handleSubmit']);
const dialogVisible = ref(props.visible);
watch(() => props.visible, value => { dialogVisible.value = value; });
watch(dialogVisible, value => { if (!value) emit('handleClose'); });
const display = value => value === null || value === undefined || value === '' ? '未提供' : value;
const close = () => { dialogVisible.value = false; };
</script>

<style lang="scss">
.alarm-dialog {
  overflow: hidden;
  border: 4px solid #f56c6c;
  border-radius: 18px;
  box-shadow: 0 0 0 100vmax rgba(35, 12, 12, .42), 0 0 42px rgba(245, 70, 70, .48);
  animation: alarm-enter .28s ease-out, alarm-frame 1.8s ease-in-out infinite;
  .el-dialog__header { padding: 0; margin: 0; }
  .el-dialog__body { padding: 25px 32px 10px; }
  .el-dialog__footer { padding: 10px 32px 26px; }
  .el-dialog__headerbtn { display: none; }
}
.alarm-header {
  position: relative;
  display: flex;
  height: 84px;
  align-items: center;
  justify-content: center;
  gap: 18px;
  color: #fff;
  background: linear-gradient(110deg, #f05252, #ff823b 55%, #f45c4c);
  .header-title { font-size: 28px; font-weight: 900; letter-spacing: 10px; text-shadow: 0 2px 5px rgba(120, 20, 20, .32); }
  .header-icon { display: grid; width: 28px; height: 28px; place-items: center; border: 3px solid #ffe0a1; border-radius: 50%; color: #ffe0a1; font-size: 20px; font-weight: 900; animation: icon-flash .8s steps(2, end) infinite; }
  .header-close { position: absolute; top: 17px; right: 20px; border: 0; background: transparent; color: white; font-size: 32px; line-height: 1; cursor: pointer; opacity: .9; }
}
.alarm-content { color: #303133; }
.hazard-strip {
  position: relative;
  display: grid;
  height: 52px;
  place-items: center;
  overflow: hidden;
  border-radius: 8px;
  background: repeating-linear-gradient(45deg, #171717 0 16px, #171717 16px 22px, #ffd400 22px 38px, #ffd400 38px 44px);
  background-size: 62px 62px;
  animation: hazard-move .8s linear infinite;
  .hazard-label { display: flex; align-items: center; gap: 10px; padding: 6px 18px; border-radius: 4px; background: rgba(20, 20, 20, .84); color: #ffdc36; font-size: 17px; font-weight: 800; letter-spacing: 2px; }
  .pulse-dot { width: 10px; height: 10px; border-radius: 50%; background: #ff4d4f; box-shadow: 0 0 0 0 rgba(255, 77, 79, .8); animation: dot-pulse 1s infinite; }
}
.alarm-details { display: grid; grid-template-columns: 1fr 1fr; gap: 18px 28px; padding: 27px 4px 22px; }
.detail-item { display: flex; min-width: 0; align-items: baseline; gap: 10px; font-size: 16px;
  span { flex: none; color: #858b95; font-weight: 600; }
  strong { overflow-wrap: anywhere; color: #252932; font-size: 17px; font-weight: 750; }
}
.value-item strong { color: #e5484d; font-size: 25px; text-shadow: 0 0 12px rgba(229, 72, 77, .24); animation: value-pulse 1.1s ease-in-out infinite; }
.description-item { grid-column: 1 / -1; }
.alarm-note { display: flex; align-items: center; justify-content: center; gap: 9px; padding: 8px 0 5px; color: #e5484d; font-size: 16px; font-weight: 800; }
.note-mark { display: grid; width: 21px; height: 21px; place-items: center; border: 2px solid #e5484d; border-radius: 50%; }
.alarm-actions { display: flex; justify-content: flex-end; gap: 14px; .el-button { min-width: 110px; height: 44px; font-size: 16px; font-weight: 700; } .view-button { box-shadow: 0 4px 14px rgba(245, 108, 108, .35); } }
@keyframes hazard-move { to { background-position: 62px 0; } }
@keyframes icon-flash { 50% { opacity: .38; transform: scale(.88); } }
@keyframes dot-pulse { 70% { box-shadow: 0 0 0 9px rgba(255, 77, 79, 0); } 100% { box-shadow: 0 0 0 0 rgba(255, 77, 79, 0); } }
@keyframes value-pulse { 50% { text-shadow: 0 0 18px rgba(229, 72, 77, .55); transform: scale(1.06); } }
@keyframes alarm-frame { 50% { box-shadow: 0 0 0 100vmax rgba(35, 12, 12, .46), 0 0 48px rgba(245, 70, 70, .68); } }
@keyframes alarm-enter { from { opacity: 0; transform: translateY(18px) scale(.97); } to { opacity: 1; transform: translateY(0) scale(1); } }
@media (max-width: 600px) {
  .alarm-dialog { .el-dialog__body { padding: 18px 18px 8px; } .el-dialog__footer { padding: 8px 18px 20px; } }
  .alarm-header { height: 70px; .header-title { font-size: 22px; letter-spacing: 6px; } }
  .alarm-details { grid-template-columns: 1fr; gap: 13px; padding: 20px 0; }
  .description-item { grid-column: auto; }
  .alarm-note { font-size: 14px; text-align: center; }
}
</style>
