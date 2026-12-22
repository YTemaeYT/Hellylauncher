using UnityEngine;

public class CameraFollow : MonoBehaviour
{
    public Transform target;
    public float distance = 6.5f;
    public float height = 2.4f;
    public float smooth = 12f;

    void LateUpdate()
    {
        if (target == null) return;
        Vector3 desired = target.position - target.forward * distance + Vector3.up * height;
        transform.position = Vector3.Lerp(transform.position, desired, smooth * Time.deltaTime);
        transform.LookAt(target.position + Vector3.up * 0.35f);
    }
}
