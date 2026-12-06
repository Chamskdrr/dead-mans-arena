package fr.deadmansarena.model.combat;

public class AggressiveAi implements AiStrategy{
    @Override
    public Decision chooseAction(Fighter self, Battle battle) {
        Fighter weakest = null;
        for (Fighter candidate : battle.getLivingOpponentsOf(self)) {
            if (weakest == null || candidate.getBeing().getHp() < weakest.getBeing().getHp()) {
                weakest = candidate;
            }
        }
        return new Decision(new Attack(), weakest);
    }
}
