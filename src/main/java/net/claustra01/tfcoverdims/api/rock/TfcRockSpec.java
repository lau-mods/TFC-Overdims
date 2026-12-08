package net.claustra01.tfcoverdims.api.rock;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.util.registry.RegistryRock;

/**
 * Specification describing which TFC-compatible rock blocks and items to register for a rock family.
 */
public final class TfcRockSpec<L extends LooseRockBlock> {
    private final String name;
    private final RegistryRock baseRock;
    private final TfcRockNaming naming;
    private final MapColor mapColor;
    private final Function<BlockBehaviour.Properties, L> looseFactory;
    @Nullable
    private final Supplier<? extends Block> rawBlock;
    @Nullable
    private final Supplier<? extends Item> existingBrickItem;
    @Nullable
    private final String looseRockPath;
    @Nullable
    private final String brickItemPath;
    private final Map<Rock.BlockType, String> blockTypes;

    private TfcRockSpec(Builder<L> builder) {
        this.name = Objects.requireNonNull(builder.name, "name");
        this.baseRock = Objects.requireNonNull(builder.baseRock, "baseRock");
        this.naming = Objects.requireNonNull(builder.naming, "naming");
        this.mapColor = Objects.requireNonNull(builder.mapColor, "mapColor");
        this.looseFactory = Objects.requireNonNull(builder.looseFactory, "looseFactory");
        if (builder.existingBrickItem != null && builder.registerBrick) {
            throw new IllegalArgumentException("Cannot specify both existingBrickItem and withBrickItem");
        }
        this.rawBlock = builder.rawBlock;
        this.existingBrickItem = builder.existingBrickItem;
        this.looseRockPath = builder.registerLoose
            ? (builder.loosePath != null ? builder.loosePath : naming.looseBlock(name))
            : null;
        this.brickItemPath = builder.registerBrick
            ? (builder.brickPath != null ? builder.brickPath : naming.brickItem(name))
            : null;
        Map<Rock.BlockType, String> resolvedTypes = new EnumMap<>(Rock.BlockType.class);
        builder.blockTypes.forEach((type, customPath) ->
            resolvedTypes.put(type, customPath.orElseGet(() -> naming.block(type, name))));
        this.blockTypes = Collections.unmodifiableMap(resolvedTypes);
    }

    public static Builder<LooseRockBlock> builder(String name, RegistryRock baseRock) {
        return builder(name, baseRock, LooseRockBlock::new);
    }

    public static <L extends LooseRockBlock> Builder<L> builder(
        String name,
        RegistryRock baseRock,
        Function<BlockBehaviour.Properties, L> looseFactory
    ) {
        return new Builder<>(name, baseRock, looseFactory);
    }

    public String name() {
        return name;
    }

    public RegistryRock baseRock() {
        return baseRock;
    }

    public TfcRockNaming naming() {
        return naming;
    }

    public MapColor mapColor() {
        return mapColor;
    }

    public Function<BlockBehaviour.Properties, L> looseFactory() {
        return looseFactory;
    }

    @Nullable
    public Supplier<? extends Block> rawBlock() {
        return rawBlock;
    }

    @Nullable
    public Supplier<? extends Item> existingBrickItem() {
        return existingBrickItem;
    }

    public Optional<String> looseRockPath() {
        return Optional.ofNullable(looseRockPath);
    }

    public Optional<String> brickItemPath() {
        return Optional.ofNullable(brickItemPath);
    }

    public Map<Rock.BlockType, String> blockTypes() {
        return blockTypes;
    }

    public static final class Builder<L extends LooseRockBlock> {
        private final String name;
        private final RegistryRock baseRock;
        private final Function<BlockBehaviour.Properties, L> looseFactory;
        private final Map<Rock.BlockType, Optional<String>> blockTypes = new EnumMap<>(Rock.BlockType.class);
        private TfcRockNaming naming = TfcRockNaming.FLAT;
        private MapColor mapColor;
        @Nullable
        private Supplier<? extends Block> rawBlock;
        @Nullable
        private Supplier<? extends Item> existingBrickItem;
        private boolean registerLoose;
        @Nullable
        private String loosePath;
        private boolean registerBrick;
        @Nullable
        private String brickPath;

        private Builder(
            String name,
            RegistryRock baseRock,
            Function<BlockBehaviour.Properties, L> looseFactory
        ) {
            this.name = Objects.requireNonNull(name, "name");
            this.baseRock = Objects.requireNonNull(baseRock, "baseRock");
            this.looseFactory = Objects.requireNonNull(looseFactory, "looseFactory");
            this.mapColor = Objects.requireNonNull(baseRock.color(), "baseRock.color()");
        }

        public Builder<L> naming(TfcRockNaming naming) {
            this.naming = Objects.requireNonNull(naming, "naming");
            return this;
        }

        public Builder<L> mapColor(MapColor mapColor) {
            this.mapColor = Objects.requireNonNull(mapColor, "mapColor");
            return this;
        }

        public Builder<L> rawBlock(Supplier<? extends Block> rawBlock) {
            this.rawBlock = Objects.requireNonNull(rawBlock, "rawBlock");
            return this;
        }

        public Builder<L> existingBrickItem(Supplier<? extends Item> brickItem) {
            this.existingBrickItem = Objects.requireNonNull(brickItem, "brickItem");
            return this;
        }

        public Builder<L> withLooseRock() {
            this.registerLoose = true;
            this.loosePath = null;
            return this;
        }

        public Builder<L> withLooseRock(String path) {
            this.registerLoose = true;
            this.loosePath = Objects.requireNonNull(path, "path");
            return this;
        }

        public Builder<L> withBrickItem() {
            this.registerBrick = true;
            this.brickPath = null;
            return this;
        }

        public Builder<L> withBrickItem(String path) {
            this.registerBrick = true;
            this.brickPath = Objects.requireNonNull(path, "path");
            return this;
        }

        public Builder<L> withCobble() {
            return withBlockType(Rock.BlockType.COBBLE);
        }

        public Builder<L> withCobble(String path) {
            return withBlockType(Rock.BlockType.COBBLE, path);
        }

        public Builder<L> withHardened() {
            return withBlockType(Rock.BlockType.HARDENED);
        }

        public Builder<L> withHardened(String path) {
            return withBlockType(Rock.BlockType.HARDENED, path);
        }

        public Builder<L> withBlockType(Rock.BlockType type) {
            this.blockTypes.put(Objects.requireNonNull(type, "type"), Optional.empty());
            return this;
        }

        public Builder<L> withBlockType(Rock.BlockType type, String path) {
            this.blockTypes.put(Objects.requireNonNull(type, "type"), Optional.of(Objects.requireNonNull(path, "path")));
            return this;
        }

        public TfcRockSpec<L> build() {
            return new TfcRockSpec<>(this);
        }
    }
}
