package com.example.arcaneascension.power;

import java.util.List;

public enum PowerType {
    NONE("Нет силы", 0x9CA3AF, List.of()),
    TELEKINESIS("Телекинез", 0x38BDF8, List.of(
            new AbilitySpec("tk_pull", "Гравитационный захват", 3.0f, 12),
            new AbilitySpec("tk_slam", "Тектонический удар", 6.0f, 18),
            new AbilitySpec("tk_orbit", "Орбитальный шторм", 9.0f, 22),
            new AbilitySpec("tk_crush", "Сингулярное сжатие", 14.0f, 30),
            new AbilitySpec("tk_repulse", "Волна отталкивания", 5.0f, 15)
    )),
    PARKOUR("Паркур", 0x34D399, List.of(
            new AbilitySpec("pk_dash", "Сверхзвуковой рывок", 2.0f, 10),
            new AbilitySpec("pk_vault", "Небесный прыжок", 3.5f, 12),
            new AbilitySpec("pk_blink", "Фазовый шаг", 5.0f, 16),
            new AbilitySpec("pk_wall", "Вихрь ускорения", 7.0f, 20),
            new AbilitySpec("pk_meteor", "Кометовый спуск", 8.0f, 24)
    )),
    MOB_FREEZE("Остановка мобов", 0x60A5FA, List.of(
            new AbilitySpec("mf_pulse", "Стазис-волна", 6.0f, 16),
            new AbilitySpec("mf_shard", "Кристальная клетка", 8.0f, 20),
            new AbilitySpec("mf_aura", "Поле абсолютного покоя", 12.0f, 25),
            new AbilitySpec("mf_shatter", "Хрупкий разлом", 10.0f, 22)
    )),
    PORTALS("Создание порталов", 0xC084FC, List.of(
            new AbilitySpec("pt_step", "Разлом пространства", 4.0f, 14),
            new AbilitySpec("pt_vortex", "Астральная воронка", 8.0f, 20),
            new AbilitySpec("pt_beam", "Портальный луч бездны", 10.0f, 24),
            new AbilitySpec("pt_sanctuary", "Купол измерений", 14.0f, 28),
            new AbilitySpec("pt_swap", "Обмен координатами", 6.0f, 18)
    )),
    NECROMANCY("Некромантия", 0xA855F7, List.of(
            new AbilitySpec("nc_raise", "Призыв костяного стража", 8.0f, 20),
            new AbilitySpec("nc_swarm", "Легион теней", 14.0f, 28),
            new AbilitySpec("nc_drain", "Жатва душ", 6.0f, 16),
            new AbilitySpec("nc_nova", "Взрыв некро-пламени", 10.0f, 24)
    )),
    LIGHTNING("Управление молниями", 0xFACC15, List.of(
            new AbilitySpec("lt_strike", "Небесный удар", 3.5f, 12),
            new AbilitySpec("lt_chain", "Цепная гроза", 6.5f, 18),
            new AbilitySpec("lt_cage", "Грозовой купол", 11.0f, 25),
            new AbilitySpec("lt_overdrive", "Сверхпроводник", 9.0f, 22),
            new AbilitySpec("lt_tempest", "Грозовой катаклизм", 16.0f, 35)
    )),
    SUMMON_WEAPON("Призыв оружия", 0xFB7185, List.of(
            new AbilitySpec("sw_blade", "Призвать Астральный клинок", 4.0f, 14),
            new AbilitySpec("sw_halberd", "Призвать Грозовую алебарду", 6.0f, 18),
            new AbilitySpec("sw_scythe", "Призвать Косу бездны", 8.0f, 22),
            new AbilitySpec("sw_rain", "Дождь клинков", 12.0f, 28)
    )),
    TIME_SLOW("Замедление времени", 0x2DD4BF, List.of(
            new AbilitySpec("ts_field", "Хроно-сфера", 7.0f, 18),
            new AbilitySpec("ts_bullet", "Матричный рывок", 5.0f, 15),
            new AbilitySpec("ts_echo", "Временное эхо", 9.0f, 22),
            new AbilitySpec("ts_rewind", "Откат состояния", 15.0f, 32),
            new AbilitySpec("ts_dilation", "Дилатация пространства", 12.0f, 26)
    ));

    public final String displayName;
    public final int colorHex;
    public final List<AbilitySpec> abilities;

    PowerType(String displayName, int colorHex, List<AbilitySpec> abilities) {
        this.displayName = displayName;
        this.colorHex = colorHex;
        this.abilities = abilities;
    }

    public int abilityCount() {
        return abilities.size();
    }

    public AbilitySpec getAbility(int index) {
        if (abilities.isEmpty()) return null;
        int idx = Math.floorMod(index, abilities.size());
        return abilities.get(idx);
    }

    public record AbilitySpec(String id, String name, float baseCooldownSec, int xpGain) {
        public float scaledCooldown(int level) {
            float reduction = Math.min(0.45f, (level - 1) * 0.05f);
            return Math.max(0.8f, baseCooldownSec * (1.0f - reduction));
        }
    }
}
