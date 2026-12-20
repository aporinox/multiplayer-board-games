package com.aporinox.onecard.activity;

import android.content.ClipData;
import android.os.Build;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.aporinox.onecard.OneCardApplication;
import com.aporinox.onecard.R;
import com.aporinox.onecard.game.Game;
import com.aporinox.onecard.game.card.Card;
import com.aporinox.onecard.game.card.CardSuit;
import com.aporinox.onecard.game.card.attack.AttackCard;
import com.aporinox.onecard.game.player.Player;
import com.aporinox.onecard.network.packet.Packet;
import com.aporinox.onecard.network.packet.ingame.PacketEndTurn;
import com.aporinox.onecard.network.packet.ingame.PacketPlayAdditionalCard;
import com.aporinox.onecard.network.packet.ingame.PacketPlayCard;

public class GameActivity extends AppCompatActivity {

    private LinearLayout[] opponentContainers;
    private TextView[] opponentNames;
    int[][] cardIds = new int[][] {
            {R.id.opponent1_card1, R.id.opponent1_card2, R.id.opponent1_card3,
                    R.id.opponent1_card4, R.id.opponent1_card5},
            {R.id.opponent2_card1, R.id.opponent2_card2, R.id.opponent2_card3,
                    R.id.opponent2_card4, R.id.opponent2_card5},
            {R.id.opponent3_card1, R.id.opponent3_card2, R.id.opponent3_card3,
                    R.id.opponent3_card4, R.id.opponent3_card5}
    };;
    private RelativeLayout centerCards;
    private TextView turnAlert;
    private TextView damageAlert;
    private ImageView usedCardview;

    private Button endTurnButton;

    private LinearLayout playerHand;

    private int CARD_WIDTH;
    private int CARD_HEIGHT;

    @Override
    public void onBackPressed() {
        // 백버튼 비활성화
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        fullScreen();
        setContentView(R.layout.activity_game);
        initVariables();

        Game.getInstance().setContext(this);
        initOpponent();

        endTurnButton.setOnClickListener(v -> {
            endPlayerTurn();
        });
        setupDragAndDrop();

        // Observe cardsLiveData
        Game.getInstance().getPlayerMP().getCardsLiveData().observe(this, cards -> {
            playerHand.removeAllViews();
            for (Card card : cards) {
                addCardToPlayerHand(card);
            }
        });
    }

    private void endPlayerTurn() {
        if (Game.getInstance().isInTurn()) {
            OneCardApplication app = (OneCardApplication) getApplication();
            app.sendPacket(new PacketEndTurn(
                    Game.getInstance().getPlayerMP().getClientID()
            ));
        }
    }

    private void fullScreen() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
        );
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
            layoutParams.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(layoutParams);
        }
    }

    private void initVariables() {
        CARD_WIDTH = (int) (103 * getResources().getDisplayMetrics().density * 0.6);
        CARD_HEIGHT = (int) (138 * getResources().getDisplayMetrics().density * 0.6);

        playerHand = findViewById(R.id.player_hand);
        centerCards = findViewById(R.id.center_cards);
        turnAlert = findViewById(R.id.current_turn_text);
        damageAlert = findViewById(R.id.damage_text);
        usedCardview = findViewById(R.id.used_card);

        opponentContainers = new LinearLayout[] {
                findViewById(R.id.opponent1_container),
                findViewById(R.id.opponent2_container),
                findViewById(R.id.opponent3_container)
        };

        opponentNames = new TextView[] {
                findViewById(R.id.opponent1_name),
                findViewById(R.id.opponent2_name),
                findViewById(R.id.opponent3_name)
        };

        endTurnButton = findViewById(R.id.end_turn_button);
    }

    private void initOpponent() {

        int count = 0;
        int index = Game.getInstance().getPlayers().indexOf(Game.getInstance().getPlayerMP());
        for (int i = 1; i < Game.getInstance().getPlayers().size(); i++) {
            int PlayerIndex = (index + i) % Game.getInstance().getPlayers().size();
            Player player = Game.getInstance().getPlayers().get(PlayerIndex);
            opponentContainers[count].setVisibility(View.VISIBLE);
            opponentNames[count].setText(player.getUsername());
            player.setOpponentIndex(count);
            count++;
        }
        for (int i = count; i < 3; i++) {
            opponentContainers[i].setVisibility(View.GONE);
        }
    }

    // 카드 수에 따라 미리 추가된 ImageView의 visibility를 설정
    public void updateOpponentCards(int opponentIndex, int cardCount) {
        if (cardCount > 5) {
            cardCount = 5;
        }

        for (int i = 0; i < 5; i++) {
            ImageView card = findViewById(cardIds[opponentIndex][i]);
            if (i < cardCount) {
                card.setVisibility(View.VISIBLE);
            } else {
                card.setVisibility(View.GONE);
            }
        }
    }

    private void addCardToPlayerHand(Card card) {
        ImageView cardview = new ImageView(this);
        cardview.setImageResource(getCardResId(card.getValue(), card.getSuit()));
        cardview.setTag(R.id.card_value, card.getValue());
        cardview.setTag(R.id.card_suit, card.getSuit().ordinal());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(CARD_WIDTH, CARD_HEIGHT);
        params.setMargins(8, 8, 8, 8);
        cardview.setLayoutParams(params);

        // 터치 리스너로 드래그 시작
        cardview.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                ClipData data = ClipData.newPlainText("", "");
                View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(view);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    view.startDragAndDrop(data, shadowBuilder, view, 0);
                } else {
                    view.startDrag(data, shadowBuilder, view, 0);
                }
                return true;
            }
            return false;
        });

        playerHand.addView(cardview);
    }

    private int getCardResId(int value, CardSuit suit) {
        String resourceName = "card_" + suit.toString().toLowerCase() + "_" + value;
        return getResources().getIdentifier(resourceName, "drawable", getPackageName());
    }

    public void setUsedCard(int value, CardSuit suit) {
        usedCardview.setImageResource(getCardResId(value, suit));
    }

    public void setTurnAlert(int clientID) {
        Player player = Game.getInstance().getPlayer(clientID);
        turnAlert.setText(player.getUsername() + "'s Turn");
    }

    public void setDamageAlert(int damage) {
        damageAlert.setText("Damage: " + damage);
    }

    // 드롭 대상(중앙 카드 영역)에 드래그 리스너 설정
    private void setupDragAndDrop() {
        centerCards.setOnDragListener((v, event) -> {
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return true;
                case DragEvent.ACTION_DRAG_ENTERED:
                    v.setBackgroundColor(0xFFE0E0E0); // 드래그 영역 강조 (옵션)
                    return true;
                case DragEvent.ACTION_DRAG_EXITED:
                    v.setBackgroundColor(0x00000000); // 강조 해제
                    return true;
                case DragEvent.ACTION_DROP:
                    v.setBackgroundColor(0x00000000);
                    if (Game.getInstance().isInTurn()) {

                        View draggedView = (View) event.getLocalState();
                        Card usedCard = Game.getInstance().getlastUsedCard();
                        Card thisCard = Game.getInstance().getCard(
                                (int) draggedView.getTag(R.id.card_value),
                                CardSuit.values()[(int) draggedView.getTag(R.id.card_suit)]
                        );


                        if(Game.getInstance().isUnderAttack()) {
                            AttackCard usedAttackCard = (AttackCard) usedCard;
                            if (!Game.getInstance().hasPlayedThisTurn()) {
                                if (usedAttackCard.isPlayableUnderWhenAttack(thisCard)) {
                                    OneCardApplication app = (OneCardApplication) getApplication();
                                    app.sendPacket(new PacketPlayCard(
                                            Game.getInstance().getPlayerMP().getClientID(),
                                            (int) draggedView.getTag(R.id.card_value),
                                            (int) draggedView.getTag(R.id.card_suit)
                                    ));
                                }
                            }
                            else {
                                if (usedAttackCard.isStackableUnderWhenAttack(thisCard)) {
                                    OneCardApplication app = (OneCardApplication) getApplication();
                                    app.sendPacket(new PacketPlayAdditionalCard(
                                            Game.getInstance().getPlayerMP().getClientID(),
                                            (int) draggedView.getTag(R.id.card_value),
                                            (int) draggedView.getTag(R.id.card_suit)
                                    ));
                                }
                            }
                        }
                        else {
                            if (!Game.getInstance().hasPlayedThisTurn()) {

                                if (usedCard.isPlayableUnder(thisCard)) {
                                    OneCardApplication app = (OneCardApplication) getApplication();
                                    app.sendPacket(new PacketPlayCard(
                                            Game.getInstance().getPlayerMP().getClientID(),
                                            (int) draggedView.getTag(R.id.card_value),
                                            (int) draggedView.getTag(R.id.card_suit)
                                    ));
                                }
                            }
                            else {
                                if (usedCard.isStackableUnder(thisCard)) {
                                    OneCardApplication app = (OneCardApplication) getApplication();
                                    app.sendPacket(new PacketPlayAdditionalCard(
                                            Game.getInstance().getPlayerMP().getClientID(),
                                            (int) draggedView.getTag(R.id.card_value),
                                            (int) draggedView.getTag(R.id.card_suit)
                                    ));
                                }
                            }
                        }
                    }
                    return true;
                case DragEvent.ACTION_DRAG_ENDED:
                    v.setBackgroundColor(0x00000000);
                    return true;
                default:
                    break;
            }
            return false;
        });
    }

    public void sendPacket(Packet packet) {
        OneCardApplication app = (OneCardApplication) getApplication();
        app.sendPacket(packet);
    }

    public void outOfGame(int OpponentIndex) {
        opponentContainers[OpponentIndex].setVisibility(View.GONE);
    }


}
