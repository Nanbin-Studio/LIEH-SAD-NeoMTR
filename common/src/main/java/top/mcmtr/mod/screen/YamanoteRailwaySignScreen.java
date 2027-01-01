package top.mcmtr.mod.screen;

import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mtr.client.ClientData;
import mtr.client.CustomResources;
import mtr.client.IDrawing;
import mtr.data.DataConverter;
import mtr.data.IGui;
import mtr.data.NameColorDataBase;
import mtr.data.Platform;
import mtr.data.Station;
import mtr.mappings.MatrixStackWrapper;
import mtr.mappings.Text;
import mtr.screen.DashboardListSelectorScreen;
import mtr.screen.ImageButton;
import mtr.screen.base.MTRScreen;
import mtr.util.UtilitiesClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;
import top.mcmtr.Constants;
import top.mcmtr.mod.InitClient;
import top.mcmtr.mod.blocks.BlockYamanoteRailwaySign;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketUpdateYamanoteRailwaySignConfig;
import top.mcmtr.mod.render.RenderYamanoteRailwaySign;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class YamanoteRailwaySignScreen extends MTRScreen implements IGui {
    private int editingIndex;
    private int page;
    private int totalPages;
    private int columns;
    private int rows;
    private final BlockPos signPos;
    private final int length;
    private final String[] signIds;
    private final LongAVLTreeSet selectedIds;
    private final List<NameColorDataBase> exitsForList = new ArrayList<>();
    private final List<NameColorDataBase> platformsForList = new ArrayList<>();
    private final List<NameColorDataBase> routesForList = new ArrayList<>();
    private final List<NameColorDataBase> stationsForList = new ArrayList<>();
    private final ObjectArrayList<String> allSignIds = new ObjectArrayList<>();
    private final Button[] buttonsEdit;
    private final Button[] buttonsSelection;
    private final Button buttonClear;
    private final ImageButton buttonPrevPage;
    private final ImageButton buttonNextPage;
    private static final int SIGN_SIZE = 32;
    private static final int SIGN_BUTTON_SIZE = 16;
    private static final int BUTTON_Y_START = SIGN_SIZE + SQUARE_SIZE + SQUARE_SIZE / 2;

    public YamanoteRailwaySignScreen(BlockPos signPos) {
        super(Text.literal(""));
        editingIndex = -1;
        this.signPos = signPos;
        final ClientLevel world = Minecraft.getInstance().level;

        allSignIds.addAll(RenderYamanoteRailwaySign.getSortedSignIds());

        final Station station = InitClient.findStation(signPos);
        if (station != null) {
            try {
                final Map<String, List<String>> exits = station.getGeneratedExits();
                final List<String> exitParents = new ArrayList<>(exits.keySet());
                exitParents.sort(String::compareTo);
                exitParents.forEach(exitParent -> {
                    final List<String> destinations = exits.get(exitParent);
                    exitsForList.add(new DataConverter(Station.serializeExit(exitParent), exitParent + " " + (destinations.size() > 0 ? destinations.get(0) : ""), 0));
                });

                final List<Platform> platforms = new ArrayList<>(ClientData.DATA_CACHE.requestStationIdToPlatforms(station.id).values());
                Collections.sort(platforms);
                platforms.stream().map(platform -> new DataConverter(platform.id, platform.name + " " + IGui.mergeStations(ClientData.DATA_CACHE.requestPlatformIdToRoutes(platform.id).stream().map(route -> route.stationDetails.get(route.stationDetails.size() - 1).stationName).collect(Collectors.toList())), 0)).forEach(platformsForList::add);

                ClientData.DATA_CACHE.getAllRoutesIncludingConnectingStations(station).forEach((color, route) -> routesForList.add(new DataConverter(route.color, route.name, route.color)));
                ClientData.DATA_CACHE.getConnectingStationsIncludingThisOne(station).forEach(connectingStation -> stationsForList.add(new DataConverter(connectingStation.id, connectingStation.name, connectingStation.color)));
            } catch (Exception e) {
                Constants.logException(e, "Yamanote Railway Sign Screen Initialization Exception");
            }
        }

        if (world != null && world.getBlockEntity(signPos) instanceof BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity) {
            final BlockEntity entity = world.getBlockEntity(signPos);
            signIds = ((BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity) entity).getSignIds();
            selectedIds = ((BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity) entity).getSelectedIds();
            if (world.getBlockState(signPos).getBlock() instanceof BlockYamanoteRailwaySign) {
                length = ((BlockYamanoteRailwaySign) world.getBlockState(signPos).getBlock()).length;
            } else {
                length = 0;
            }
        } else {
            length = 0;
            signIds = new String[0];
            selectedIds = new LongAVLTreeSet();
        }

        buttonsEdit = new Button[length];
        for (int i = 0; i < buttonsEdit.length; i++) {
            final int index = i;
            buttonsEdit[i] = UtilitiesClient.newButton(Text.translatable("selectWorld.edit"), button -> edit(index));
        }

        buttonsSelection = new Button[allSignIds.size()];
        for (int i = 0; i < allSignIds.size(); i++) {
            final int index = i;
            buttonsSelection[i] = UtilitiesClient.newButton(SIGN_BUTTON_SIZE, Text.literal(""), button -> setNewSignId(allSignIds.get(index)));
        }

        buttonClear = UtilitiesClient.newButton(Text.translatable("gui.mtr.reset_sign"), button -> setNewSignId(null));
        buttonPrevPage = new ImageButton(0, 0, 0, SQUARE_SIZE, 0, 0, 20, Identifier.parse("mtr:textures/gui/icon_left.png"), 20, 40, button -> setPage(page - 1));
        buttonNextPage = new ImageButton(0, 0, 0, SQUARE_SIZE, 0, 0, 20, Identifier.parse("mtr:textures/gui/icon_right.png"), 20, 40, button -> setPage(page + 1));
    }

    @Override
    protected void init() {
        super.init();

        for (int i = 0; i < buttonsEdit.length; i++) {
            IDrawing.setPositionAndWidth(buttonsEdit[i], (width - SIGN_SIZE * length) / 2 + i * SIGN_SIZE, SIGN_SIZE, SIGN_SIZE);
            addRenderableWidget(buttonsEdit[i]);
        }

        columns = Math.max((width - SIGN_BUTTON_SIZE * 3) / (SIGN_BUTTON_SIZE * 8) * 2, 1);
        rows = Math.max((height - SIGN_SIZE - SQUARE_SIZE * 4) / SIGN_BUTTON_SIZE, 1);

        final int xOffsetSmall = (width - SIGN_BUTTON_SIZE * (columns * 4 + 3)) / 2 + SIGN_BUTTON_SIZE;
        final int xOffsetBig = xOffsetSmall + SIGN_BUTTON_SIZE * (columns + 1);

        totalPages = loopSigns((index, x, y, isBig) -> {
            IDrawing.setPositionAndWidth(buttonsSelection[index], (isBig ? xOffsetBig : xOffsetSmall) + x, BUTTON_Y_START + y, isBig ? SIGN_BUTTON_SIZE * 3 : SIGN_BUTTON_SIZE);
            buttonsSelection[index].visible = false;
            addRenderableWidget(buttonsSelection[index]);
        }, true);

        final int buttonClearX = (width - PANEL_WIDTH - SQUARE_SIZE * 4) / 2;
        final int buttonY = height - SQUARE_SIZE * 2;

        IDrawing.setPositionAndWidth(buttonClear, buttonClearX, buttonY, PANEL_WIDTH);
        buttonClear.visible = false;
        addRenderableWidget(buttonClear);

        IDrawing.setPositionAndWidth(buttonPrevPage, buttonClearX + PANEL_WIDTH, buttonY, SQUARE_SIZE);
        buttonPrevPage.visible = false;
        addRenderableWidget(buttonPrevPage);
        IDrawing.setPositionAndWidth(buttonNextPage, buttonClearX + PANEL_WIDTH + SQUARE_SIZE * 3, buttonY, SQUARE_SIZE);
        buttonNextPage.visible = false;
        addRenderableWidget(buttonNextPage);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
        try {
            for (int i = 0; i < signIds.length; i++) {
                if (signIds[i] != null) {
                    RenderYamanoteRailwaySign.drawSign(new MatrixStackWrapper.Matrix3x2f(guiGraphics.pose()), true, null, font, signPos, signIds[i], (width - SIGN_SIZE * length) / 2F + i * SIGN_SIZE, 0, SIGN_SIZE, RenderYamanoteRailwaySign.getMaxWidth(signIds, i, false), RenderYamanoteRailwaySign.getMaxWidth(signIds, i, true), selectedIds, Direction.UP, 0, (textureId, x, y, size, flipTexture) -> guiGraphics.blit(RenderPipelines.GUI_TEXTURED, textureId, (int) x, (int) y, 0, 0, (int) size, (int) size, (int) (flipTexture ? -size : size), (int) size), new IDrawing.TextDrawingCallback.GUI(guiGraphics));
                }
            }

            if (editingIndex >= 0) {
                final int xOffsetSmall = (width - SIGN_BUTTON_SIZE * (columns * 4 + 3)) / 2 + SIGN_BUTTON_SIZE;
                final int xOffsetBig = xOffsetSmall + SIGN_BUTTON_SIZE * (columns + 1);

                loopSigns((index, x, y, isBig) -> {
                    final String signId = allSignIds.get(index);
                    final CustomResources.CustomSign sign = RenderYamanoteRailwaySign.getSign(signId);
                    if (sign != null) {
                        final boolean moveRight = sign.hasCustomText() && sign.flipCustomText;
                        RenderYamanoteRailwaySign.drawSign(new MatrixStackWrapper.Matrix3x2f(guiGraphics.pose()), true, null, font, signPos, signId, (isBig ? xOffsetBig : xOffsetSmall) + x + (moveRight ? SIGN_BUTTON_SIZE * 2 : 0), BUTTON_Y_START + y, SIGN_BUTTON_SIZE, 2, 2, selectedIds, Direction.UP, 0, (textureId, x1, y1, size, flipTexture) -> guiGraphics.blit(RenderPipelines.GUI_TEXTURED, textureId, (int) x1, (int) y1, 0, 0, (int) size, (int) size, (int) (flipTexture ? -size : size), (int) size), new IDrawing.TextDrawingCallback.GUI(guiGraphics));
                    }
                }, false);

                guiGraphics.centeredText(font, String.format("%s/%s", page + 1, totalPages), (width - PANEL_WIDTH - SQUARE_SIZE * 4) / 2 + PANEL_WIDTH + SQUARE_SIZE * 2, height - SQUARE_SIZE * 2 + TEXT_PADDING, ARGB_WHITE);
            }
        } catch (Exception e) {
            Constants.logException(e, "Yamanote Railway Sign Screen Render Exception");
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double amount) {
        setPage(page + (int) Math.signum(-amount));
        return super.mouseScrolled(mouseX, mouseY, scrollX, amount);
    }

    @Override
    public void onClose() {
        super.onClose();
        MSDNetworking.sendPacketToServer(new MSDPacketUpdateYamanoteRailwaySignConfig(signPos, selectedIds, signIds));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        for (Button button : buttonsEdit) {
            button.active = true;
        }
        for (Button button : buttonsSelection) {
            button.visible = false;
        }
        editingIndex = -1;
    }

    private int loopSigns(LoopSignsCallback loopSignsCallback, boolean ignorePage) {
        final int pageCount = rows * columns;
        int indexSmall = 0;
        int indexBig = 0;
        int columnSmall = 0;
        int columnBig = 0;
        int rowSmall = 0;
        int rowBig = 0;
        int totalPagesSmallCount = 1;
        int totalPagesBigCount = 1;
        for (int i = 0; i < allSignIds.size(); i++) {
            final CustomResources.CustomSign sign = RenderYamanoteRailwaySign.getSign(allSignIds.get(i));
            final boolean isBig = sign != null && sign.hasCustomText();

            final boolean onPage = (isBig ? indexBig : indexSmall) / pageCount == page;
            buttonsSelection[i].visible = onPage;
            if (ignorePage || onPage) {
                loopSignsCallback.loopSignsCallback(i, (isBig ? columnBig * 3 : columnSmall) * SIGN_BUTTON_SIZE, (isBig ? rowBig : rowSmall) * SIGN_BUTTON_SIZE, isBig);
            }

            if (isBig) {
                columnBig++;
                if (totalPagesBigCount < 0) {
                    totalPagesBigCount = -totalPagesBigCount + 1;
                }
                if (columnBig >= columns) {
                    columnBig = 0;
                    rowBig++;
                    if (rowBig >= rows) {
                        rowBig = 0;
                        totalPagesBigCount = -totalPagesBigCount;
                    }
                }
                indexBig++;
            } else {
                columnSmall++;
                if (totalPagesSmallCount < 0) {
                    totalPagesSmallCount = -totalPagesSmallCount + 1;
                }
                if (columnSmall >= columns) {
                    columnSmall = 0;
                    rowSmall++;
                    if (rowSmall >= rows) {
                        rowSmall = 0;
                        totalPagesSmallCount = -totalPagesSmallCount;
                    }
                }
                indexSmall++;
            }
        }
        return Math.max(Math.abs(totalPagesBigCount), Math.abs(totalPagesSmallCount));
    }

    private void edit(int editingIndex) {
        this.editingIndex = editingIndex;
        for (Button button : buttonsEdit) {
            button.active = true;
        }
        buttonClear.visible = true;
        setPage(page);
        buttonsEdit[editingIndex].active = false;
    }

    private void setNewSignId(@Nullable String newSignId) {
        if (editingIndex >= 0 && editingIndex < signIds.length) {
            signIds[editingIndex] = newSignId;
            final boolean isExitLetter = newSignId != null && RenderYamanoteRailwaySign.matchesSignType(newSignId, "EXIT_LETTER", "exit_letter");
            final boolean isPlatform = newSignId != null && RenderYamanoteRailwaySign.matchesSignType(newSignId, "PLATFORM", "platform");
            final boolean isLine = newSignId != null && RenderYamanoteRailwaySign.matchesSignType(newSignId, "LINE", "line");
            final boolean isStation = newSignId != null && RenderYamanoteRailwaySign.matchesSignType(newSignId, "STATION", "station");
            if (isExitLetter || isPlatform || isLine || isStation) {
                UtilitiesClient.setScreen(minecraft, new DashboardListSelectorScreen(this, isExitLetter ? exitsForList : isPlatform ? platformsForList : isLine ? routesForList : stationsForList, selectedIds, false, false));
            }
        }
    }

    private void setPage(int newPage) {
        page = Mth.clamp(newPage, 0, totalPages - 1);
        buttonPrevPage.visible = editingIndex >= 0 && page > 0;
        buttonNextPage.visible = editingIndex >= 0 && page < totalPages - 1;
    }

    @FunctionalInterface
    private interface LoopSignsCallback {
        void loopSignsCallback(int index, int x, int y, boolean isBig);
    }
}
