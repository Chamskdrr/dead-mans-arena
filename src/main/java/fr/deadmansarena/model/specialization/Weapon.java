    package fr.deadmansarena.model.specialization;

    /**
     * Les armes de l'armurerie : en prenant une arme, le joueur choisit sa spécialisation
     * (bouclier = Guerrier, épée = DPS, bâton = Mage, relique = Soigneur).
     */
    public enum Weapon {
        /** Le bouclier : Guerrier. */
        SHIELD("Bouclier"),
        /** L'épée : DPS physique. */
        SWORD("Épée"),
        /** Le bâton : Mage (DPS magique, il faut du Mana). */
        STAFF("Bâton"),
        /** La relique sacrée : Soigneur (il faut du Sacré, ou de la Forêt pour un elfe). */
        RELIC("Relique");

        /** Le nom affiché au joueur, en français. */
        private final String displayName;

        /**
         * Associe son nom affiché à l'arme.
         *
         * @param displayName le nom affiché au joueur
         */
        Weapon(String displayName) {
            this.displayName = displayName;
        }

        /**
         * Le nom de l'arme, tel qu'il s'affiche au joueur.
         *
         * @return le nom en français (« Bouclier », « Épée »…)
         */
        public String getDisplayName() {
            return displayName;
        }

        /**
         * Fabrique la spécialisation que donne cette arme. Une nouvelle à chaque appel : chaque joueur
         * doit avoir la sienne, pour qu'une modification de l'un ne touche jamais l'autre.
         *
         * @return la spécialisation correspondant à l'arme
         * @throws IllegalStateException si une arme n'est pas traitée (on ne doit jamais y arriver)
         */
        public Specialization specialization() {
            // switch (this) : « this » est l'arme sur laquelle on appelle la méthode (Weapon.SWORD.specialization() → case SWORD)
            switch (this) {
                case SHIELD:
                    return new Warrior();
                case SWORD:
                    return new Dps(DpsVariant.PHYSICAL);
                case STAFF:
                    return new Dps(DpsVariant.MAGE);
                case RELIC:
                    return new Healer();
            }
            // Java ne sait pas que le switch couvre toutes les armes : si on en ajoute une sans la traiter, on le saura ici
            throw new IllegalStateException("Arme inconnue : " + this);
        }
    }
