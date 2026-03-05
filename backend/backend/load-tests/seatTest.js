import http from "k6/http";
import { sleep, check } from "k6";

export const options = {
    vus: 100,        // number of virtual users
    duration: "30s", // test duration
};

export default function () {
    const res = http.get(
        "http://localhost:8080/api/matches/2/seats"
    );

    check(res, {
        "status is 200": (r) => r.status === 200,
    });

    sleep(1);
}
