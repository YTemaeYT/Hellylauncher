using UnityEngine;

public class EternityEnemy : MonoBehaviour
{
    public int maxHealth = 100;
    public int health = 100;

    public void TakeDamage(int amount)
    {
        health = Mathf.Max(0, health - amount);
        EternityHUD.SetMessage(health <= 0 ? "Противник повержен!" : "Попадание: -" + amount);
        if (health <= 0) gameObject.SetActive(false);
    }
}
