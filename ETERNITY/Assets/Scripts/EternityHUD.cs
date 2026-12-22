using UnityEngine;

public class EternityHUD : MonoBehaviour
{
    static string message = "Добро пожаловать в ETERNITY";
    static float messageUntil;
    EternityPlayerController player;

    public static void SetMessage(string value)
    {
        message = value;
        messageUntil = Time.time + 2.2f;
    }

    void Start() { player = FindObjectOfType<EternityPlayerController>(); }

    void OnGUI()
    {
        GUI.color = new Color(0.08f, 0.10f, 0.18f, 0.88f);
        GUI.Box(new Rect(16, 16, 260, 74), GUIContent.none);
        GUI.color = Color.white;
        GUI.Label(new Rect(30, 25, 240, 25), "<b>ETERNITY</b>  |  ПРОТОТИП");
        GUI.Label(new Rect(30, 52, 240, 25), "WASD • ПКМ + мышь • ЛКМ / J");
        if (Time.time < messageUntil)
        {
            GUI.color = new Color(0.35f, 0.22f, 0.65f, 0.92f);
            GUI.Box(new Rect(Screen.width / 2f - 115, 24, 230, 38), GUIContent.none);
            GUI.color = Color.white;
            GUI.Label(new Rect(Screen.width / 2f - 100, 34, 210, 25), message);
        }

        if (Application.isMobilePlatform && player != null)
        {
            GUI.color = new Color(0.12f, 0.13f, 0.22f, 0.72f);
            if (GUI.RepeatButton(new Rect(28, Screen.height - 115, 62, 62), "◀"))
                player.SetMobileMove(new Vector2(-1, 0));
            else if (GUI.RepeatButton(new Rect(152, Screen.height - 115, 62, 62), "▶"))
                player.SetMobileMove(new Vector2(1, 0));
            else if (GUI.RepeatButton(new Rect(90, Screen.height - 177, 62, 62), "▲"))
                player.SetMobileMove(new Vector2(0, 1));
            else if (GUI.RepeatButton(new Rect(90, Screen.height - 53, 62, 45), "▼"))
                player.SetMobileMove(new Vector2(0, -1));
            else player.SetMobileMove(Vector2.zero);

            if (GUI.Button(new Rect(Screen.width - 115, Screen.height - 110, 92, 82), "ATTACK"))
                player.MobileAttack();
            if (GUI.Button(new Rect(Screen.width - 220, Screen.height - 82, 82, 54), "JUMP"))
                player.MobileJump();
        }
    }
}
