package dev.encantamientos;

/** Grupos de objetos que se pueden activar o desactivar por separado. */
enum Category {
    MINERIA("Minería", "mineria"),
    ARMAS("Armas", "armas"),
    ARMADURA("Armadura y escudo", "armadura"),
    OTROS("Otros (caña, mechero, tijeras)", "otros");

    final String label;
    final String key;

    Category(String label, String key) {
        this.label = label;
        this.key = key;
    }
}
