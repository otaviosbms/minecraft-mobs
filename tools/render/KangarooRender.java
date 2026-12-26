import com.otavi.mobmod.client.mob.kangaroo.KangarooModel;
import com.otavi.mobmod.client.mob.kangaroo.KangarooRenderState;
import com.otavi.mobmod.entity.genetics.Sex;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/**
 * The picture of the kangaroo's variants for docs/mobs/canguru.md, drawn from KangarooModel by {@link MobRender}:
 * female (with the pouch), male, male standing up on watch, male kicking, joey, albino and melanistic.
 * <pre>./gradlew renderMob -Pmob=Kangaroo</pre>
 */
public class KangarooRender {
    /**
     * Males are 30% bigger (Kangaroo.maleScaleBonus).
     */
    private static final float MALE_SCALE = 1.3F;

    public static void main(String[] args) throws IOException {
        var normal = MobRender.texture("kangaroo", "");
        MobRender.writeSheet(List.of(
                shot("Fêmea", false, Sex.FEMALE, 1.0F, "", state -> {
                }),
                shot("Macho", false, Sex.MALE, MALE_SCALE, "", state -> {
                }),
                shot("Macho em pé, vigiando", false, Sex.MALE, MALE_SCALE, "", state -> state.standAmount = 1.0F),
                shot("Macho dando coice", false, Sex.MALE, MALE_SCALE, "", state -> state.attackProgress = 0.5F),
                shot("Filhote", true, Sex.FEMALE, 1.0F, "", state -> {
                }),
                shot("Albino", false, Sex.FEMALE, 1.0F, "_albino", state -> {
                }),
                shot("Melânico", false, Sex.FEMALE, 1.0F, "_melanistic", state -> {
                })
        ), new File(args.length > 0 ? args[0] : "docs/imagens/canguru-variantes.png"));
    }

    private static MobRender.Shot shot(String label, boolean baby, Sex sex, float scale, String suffix, Consumer<KangarooRenderState> pose) throws IOException {
        var model = new KangarooModel((baby ? KangarooModel.createJoeyLayer() : KangarooModel.createAdultLayer()).bakeRoot());
        var state = new KangarooRenderState();
        state.isBaby = baby;
        state.traits.sex = sex;
        pose.accept(state);
        model.setupAnim(state);
        return MobRender.shot(label, model.root(), MobRender.texture("kangaroo", suffix), scale);
    }
}
