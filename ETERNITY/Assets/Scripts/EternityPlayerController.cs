using UnityEngine;

[RequireComponent(typeof(CharacterController))]
public class EternityPlayerController : MonoBehaviour
{
    [Header("Movement")]
    public float moveSpeed = 5.5f;
    public float jumpHeight = 1.35f;
    public float gravity = -22f;
    public Transform cameraPivot;

    CharacterController controller;
    Vector3 velocity;
    float yaw;
    float pitch = 18f;
    Vector2 mobileMove;
    bool mobileJump;
    bool mobileAttack;

    void Awake()
    {
        controller = GetComponent<CharacterController>();
        yaw = transform.eulerAngles.y;
    }

    void Update()
    {
        ReadInput();
        HandleCombat();
    }

    void ReadInput()
    {
        Vector2 input = new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical"));
        if (input.sqrMagnitude > 1f) input.Normalize();
        if (Application.isMobilePlatform && mobileMove.sqrMagnitude > 0.01f) input = mobileMove;

        if (Input.GetMouseButton(1) && !Application.isMobilePlatform)
        {
            yaw += Input.GetAxis("Mouse X") * 3f;
            pitch -= Input.GetAxis("Mouse Y") * 2f;
            pitch = Mathf.Clamp(pitch, 5f, 65f);
        }

        if (cameraPivot != null)
            cameraPivot.rotation = Quaternion.Euler(pitch, yaw, 0f);

        Vector3 forward = Quaternion.Euler(0, yaw, 0) * Vector3.forward;
        Vector3 right = Quaternion.Euler(0, yaw, 0) * Vector3.right;
        Vector3 move = forward * input.y + right * input.x;

        if (move.sqrMagnitude > 0.01f)
            transform.rotation = Quaternion.Slerp(transform.rotation, Quaternion.LookRotation(move), 14f * Time.deltaTime);

        if (controller.isGrounded && velocity.y < 0) velocity.y = -2f;
        if ((Input.GetKeyDown(KeyCode.Space) || mobileJump) && controller.isGrounded)
            velocity.y = Mathf.Sqrt(jumpHeight * -2f * gravity);
        mobileJump = false;

        controller.Move((move.normalized * moveSpeed + velocity) * Time.deltaTime);
        velocity.y += gravity * Time.deltaTime;
    }

    void HandleCombat()
    {
        if (Input.GetMouseButtonDown(0) || Input.GetKeyDown(KeyCode.J) || mobileAttack)
        {
            mobileAttack = false;
            Collider[] hits = Physics.OverlapSphere(transform.position + transform.forward * 1.25f,
                1.35f, ~0, QueryTriggerInteraction.Ignore);
            foreach (Collider hit in hits)
            {
                EternityEnemy enemy = hit.GetComponentInParent<EternityEnemy>();
                if (enemy != null) enemy.TakeDamage(25);
            }
            EternityHUD.SetMessage("Атака!");
        }
    }

    public void SetMobileMove(Vector2 value) { mobileMove = Vector2.ClampMagnitude(value, 1f); }
    public void MobileJump() { mobileJump = true; }
    public void MobileAttack() { mobileAttack = true; }
}
