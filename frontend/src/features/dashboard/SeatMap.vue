<script setup lang="ts">
export type SeatItem = {
  id: number;
  student_id: number;
  student_name: string;
  seat_row: number;
  seat_column: number;
  behavior_score?: number;
  growth_status?: string;
};

const props = defineProps<{
  rows: number;
  columns: number;
  seats: SeatItem[];
}>();

const emit = defineEmits<{
  select: [seat: SeatItem];
}>();
</script>

<template>
  <div v-if="rows <= 0 || columns <= 0" class="empty-state">还没有创建座位布局</div>
  <div
    v-else
    class="seat-map"
    :style="{ gridTemplateColumns: `repeat(${props.columns}, minmax(92px, 1fr))` }"
  >
    <button
      v-for="seat in seats"
      :key="seat.id"
      class="seat-card"
      type="button"
      @click="emit('select', seat)"
    >
      <span class="seat-position">{{ seat.seat_row }}-{{ seat.seat_column }}</span>
      <span class="seat-avatar">{{ seat.student_name.slice(0, 1) }}</span>
      <strong>{{ seat.student_name }}</strong>
      <span class="seat-meta">净分 {{ seat.behavior_score ?? 0 }}</span>
      <span class="seat-growth">{{ seat.growth_status ?? "形象/宠物预留" }}</span>
    </button>
  </div>
</template>
